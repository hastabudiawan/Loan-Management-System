package com.lms.common.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.lms.common.error.BusinessException;
import com.lms.common.error.CommonErrorCode;
import com.lms.common.error.NotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.ProblemDetail;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @AfterEach
    void bersihkanMdc() {
        MDC.clear();
    }

    @Test
    void galatBisnisMenjadiProblemDetailDenganKodeDanCorrelationId() {
        MDC.put(CorrelationIdFilter.MDC_KEY, "abc-123");

        ProblemDetail hasil = handler.handleBusiness(
                new BusinessException(CommonErrorCode.BUSINESS_RULE_VIOLATION, "Plafon melebihi batas produk"));

        assertThat(hasil.getStatus()).isEqualTo(422);
        assertThat(hasil.getDetail()).isEqualTo("Plafon melebihi batas produk");
        assertThat(hasil.getProperties())
                .containsEntry("code", "BUSINESS_RULE_VIOLATION")
                .containsEntry("correlationId", "abc-123");
    }

    @Test
    void dataTidakDitemukanMenjadi404() {
        ProblemDetail hasil = handler.handleBusiness(new NotFoundException("Nasabah", "42"));

        assertThat(hasil.getStatus()).isEqualTo(404);
        assertThat(hasil.getDetail()).contains("Nasabah").contains("42");
        assertThat(hasil.getProperties()).containsEntry("code", "NOT_FOUND");
    }

    @Test
    void bentrokPembaruanMenjadi409() {
        ProblemDetail hasil = handler.handleOptimisticLock(new OptimisticLockingFailureException("bentrok"));

        assertThat(hasil.getStatus()).isEqualTo(409);
        assertThat(hasil.getProperties()).containsEntry("code", "CONFLICT");
    }

    @Test
    void galatTakTerdugaTidakMembocorkanPesanAsli() {
        ProblemDetail hasil = handler.handleUnexpected(new IllegalStateException("password=rahasia"));

        assertThat(hasil.getStatus()).isEqualTo(500);
        assertThat(hasil.getDetail()).doesNotContain("rahasia");
        assertThat(hasil.getProperties()).containsEntry("code", "INTERNAL_ERROR");
    }
}