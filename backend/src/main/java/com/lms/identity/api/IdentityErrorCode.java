package com.lms.identity.api;

import com.lms.common.error.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

public enum IdentityErrorCode implements ErrorCode {

    NOT_AUTHENTICATED(HttpStatus.UNAUTHORIZED),
    ACCESS_DENIED(HttpStatus.FORBIDDEN),
    USER_INACTIVE(HttpStatus.FORBIDDEN);

    private final HttpStatusCode status;

    IdentityErrorCode(HttpStatusCode status) {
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