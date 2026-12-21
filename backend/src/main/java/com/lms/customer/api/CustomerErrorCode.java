package com.lms.customer.api;

import com.lms.common.error.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

public enum CustomerErrorCode implements ErrorCode {

    BRANCH_NOT_ALLOWED(HttpStatus.FORBIDDEN),
    BRANCH_INVALID(HttpStatusCode.valueOf(422)),
    DUPLICATE_NATIONAL_ID(HttpStatus.CONFLICT),
    INVALID_TAX_ID(HttpStatusCode.valueOf(422));

    private final HttpStatusCode status;

    CustomerErrorCode(HttpStatusCode status) {
        this.status = status;
    }

    @Override
    public String code() {
        return name();
    }

    @Override
    public HttpStatusCode status() {
        return status;
    }
}