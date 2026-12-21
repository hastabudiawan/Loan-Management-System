package com.lms.common.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.lms.common.error.BusinessException;
import com.lms.common.error.CommonErrorCode;
import com.lms.common.error.NotFoundException;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.ServletWebRequest;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @AfterEach
    void bersihkanMdc() {
        MDC.clear();
    }

    @SuppressWarnings("unused")
    private void endpointContoh(String body) {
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
    void pelanggaranIntegritasDataMenjadi409TanpaMembocorkanDetail() {
        ProblemDetail hasil = handler.handleDataIntegrity(
                new DataIntegrityViolationException("duplicate key value violates unique constraint \"uk_rahasia\""));

        assertThat(hasil.getStatus()).isEqualTo(409);
        assertThat(hasil.getDetail()).doesNotContain("uk_rahasia");
        assertThat(hasil.getProperties()).containsEntry("code", "CONFLICT");
    }

    @Test
    void galatTakTerdugaTidakMembocorkanPesanAsli() {
        ProblemDetail hasil = handler.handleUnexpected(new IllegalStateException("password=rahasia"));

        assertThat(hasil.getStatus()).isEqualTo(500);
        assertThat(hasil.getDetail()).doesNotContain("rahasia");
        assertThat(hasil.getProperties()).containsEntry("code", "INTERNAL_ERROR");
    }

    @Test
    void kesalahanValidasiMenyertakanDaftarFieldYangSalah() throws Exception {
        Method method = GlobalExceptionHandlerTest.class.getDeclaredMethod("endpointContoh", String.class);
        BeanPropertyBindingResult binding = new BeanPropertyBindingResult(new Object(), "request");
        binding.addError(new FieldError("request", "nationalId", "NIK harus 16 digit angka"));
        binding.addError(new FieldError("request", "fullName", "must not be blank"));
        MethodArgumentNotValidException ex =
                new MethodArgumentNotValidException(new MethodParameter(method, 0), binding);

        ResponseEntity<Object> response = handler.handleMethodArgumentNotValid(
                ex, new HttpHeaders(), HttpStatus.BAD_REQUEST, new ServletWebRequest(new MockHttpServletRequest()));

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        ProblemDetail problem = (ProblemDetail) response.getBody();
        assertThat(problem).isNotNull();
        assertThat(problem.getProperties()).containsEntry("code", "VALIDATION_FAILED");
        assertThat((List<?>) problem.getProperties().get("errors")).hasSize(2);
    }
}