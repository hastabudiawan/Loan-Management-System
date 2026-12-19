package com.lms.common.error;

/** Pelanggaran aturan bisnis yang aman ditampilkan pesannya kepada pengguna. */
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}