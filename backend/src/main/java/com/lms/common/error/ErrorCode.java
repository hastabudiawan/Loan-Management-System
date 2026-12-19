package com.lms.common.error;

import org.springframework.http.HttpStatusCode;

/** Setiap modul boleh mendefinisikan enum ErrorCode miliknya sendiri. */
public interface ErrorCode {

    String code();

    HttpStatusCode status();
}