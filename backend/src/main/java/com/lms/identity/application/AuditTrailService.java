package com.lms.identity.application;

import com.lms.common.web.CorrelationIdFilter;
import com.lms.identity.api.AuditLogView;
import com.lms.identity.api.AuditTrail;
import com.lms.identity.domain.AuditLog;
import com.lms.identity.domain.AuditLogRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.slf4j.MDC;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditTrailService implements AuditTrail {

    private static final int MAX_DETAILS_LENGTH = 2000;
    private static final int MAX_QUERY_SIZE = 200;

    private final AuditLogRepository logs;
    private final AuditorAware<String> auditorAware;
    private final Clock clock;

    public AuditTrailService(AuditLogRepository logs, AuditorAware<String> auditorAware, Clock clock) {
        this.logs = logs;
        this.auditorAware = auditorAware;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void record(String action, String entityType, String entityId, String details) {
        save(action, entityType, entityId, details);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordIndependently(String action, String entityType, String entityId, String details) {
        save(action, entityType, entityId, details);
    }

    @Transactional(readOnly = true)
    public List<AuditLogView> latest(int limit) {
        int size = Math.min(Math.max(limit, 1), MAX_QUERY_SIZE);
        return logs.findAllByOrderByOccurredAtDesc(PageRequest.of(0, size)).stream()
                .map(l -> new AuditLogView(l.getId(), l.getOccurredAt(), l.getActor(), l.getAction(),
                        l.getEntityType(), l.getEntityId(), l.getCorrelationId(), l.getDetails()))
                .toList();
    }

    private void save(String action, String entityType, String entityId, String details) {
        String actor = auditorAware.getCurrentAuditor().orElse("system");
        logs.save(new AuditLog(
                Instant.now(clock), actor, action, entityType, entityId,
                MDC.get(CorrelationIdFilter.MDC_KEY), truncate(details)));
    }

    private static String truncate(String text) {
        if (text == null || text.length() <= MAX_DETAILS_LENGTH) {
            return text;
        }
        return text.substring(0, MAX_DETAILS_LENGTH);
    }
}