package com.lms.common.web;

import com.lms.common.error.BusinessException;
import com.lms.common.error.CommonErrorCode;
import com.lms.common.error.ErrorCode;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Pengubah semua galat menjadi ProblemDetail. Galat bawaan Spring MVC (metode tidak didukung,
 * path tidak ditemukan, dan sebagainya) ditangani kelas induk.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    static final String VALIDATION_FAILED = "VALIDATION_FAILED";

    @ExceptionHandler(BusinessException.class)
    ProblemDetail handleBusiness(BusinessException ex) {
        log.debug("Galat bisnis: {} - {}", ex.getErrorCode().code(), ex.getMessage());
        return problem(ex.getErrorCode(), ex.getMessage());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ProblemDetail handleOptimisticLock(OptimisticLockingFailureException ex) {
        return problem(CommonErrorCode.CONFLICT,
                "Data telah diubah oleh pihak lain. Muat ulang data lalu coba lagi.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Pelanggaran integritas data", ex);
        return problem(CommonErrorCode.CONFLICT, "Data bertentangan dengan data yang sudah ada.");
    }

    /**
     * Jaring pengaman terakhir. Pesan asli tidak dikirim ke klien agar detail internal tidak bocor,
     * tetapi dicatat lengkap di log bersama correlationId.
     */
    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpected(Exception ex) {
        log.error("Kesalahan tak terduga", ex);
        return problem(CommonErrorCode.INTERNAL_ERROR,
                "Terjadi kesalahan pada server. Sebutkan correlationId ini kepada administrator.");
    }

    /** Menyertakan daftar field yang gagal validasi supaya klien tahu apa yang harus diperbaiki. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Data yang dikirim tidak valid.");
        problem.setProperty("code", VALIDATION_FAILED);
        problem.setProperty("correlationId", MDC.get(CorrelationIdFilter.MDC_KEY));
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of(
                        "field", error.getField(),
                        "message", error.getDefaultMessage() == null ? "tidak valid" : error.getDefaultMessage()))
                .toList();
        problem.setProperty("errors", errors);
        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    private static ProblemDetail problem(ErrorCode errorCode, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(errorCode.status(), detail);
        problem.setProperty("code", errorCode.code());
        problem.setProperty("correlationId", MDC.get(CorrelationIdFilter.MDC_KEY));
        return problem;
    }
}