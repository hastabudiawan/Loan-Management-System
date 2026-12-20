package com.lms.identity.infrastructure.security;

import com.lms.common.web.CorrelationIdFilter;
import com.lms.identity.api.AuditTrail;
import com.lms.identity.api.IdentityErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Menangani penolakan dari @PreAuthorize. Didahulukan dari penangan galat umum supaya
 * tidak berubah menjadi galat 500, dan setiap penolakan tercatat di audit log.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AccessDeniedAdvice {

    private static final Logger log = LoggerFactory.getLogger(AccessDeniedAdvice.class);

    private final AuditTrail auditTrail;

    public AccessDeniedAdvice(AuditTrail auditTrail) {
        this.auditTrail = auditTrail;
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail handle(AccessDeniedException ex, HttpServletRequest request) {
        try {
            auditTrail.recordIndependently("ACCESS_DENIED", null, null,
                    request.getMethod() + " " + request.getRequestURI());
        } catch (RuntimeException e) {
            log.warn("Gagal mencatat penolakan akses ke audit log", e);
        }
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN, "Anda tidak memiliki hak akses untuk operasi ini.");
        problem.setProperty("code", IdentityErrorCode.ACCESS_DENIED.code());
        problem.setProperty("correlationId", MDC.get(CorrelationIdFilter.MDC_KEY));
        return problem;
    }
}