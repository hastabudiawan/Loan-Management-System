package com.lms.common.error;

public class NotFoundException extends BusinessException {

    public NotFoundException(String resource, Object id) {
        super(CommonErrorCode.NOT_FOUND, resource + " dengan id '" + id + "' tidak ditemukan");
    }
}