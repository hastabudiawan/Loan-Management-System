package com.lms.common.audit;

import java.util.Optional;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

/** Sementara: semua perubahan dicatat atas nama "system". Diganti di Bagian 2. */
@Component("auditorAware")
public class SystemAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        return Optional.of("system");
    }
}