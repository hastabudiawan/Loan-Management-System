package com.lms.masterdata.api;

import com.lms.common.error.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

public enum MasterDataErrorCode implements ErrorCode {

    DUPLICATE_CODE(HttpStatus.CONFLICT);

    private final HttpStatusCode status;

    MasterDataErrorCode(HttpStatusCode status) {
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