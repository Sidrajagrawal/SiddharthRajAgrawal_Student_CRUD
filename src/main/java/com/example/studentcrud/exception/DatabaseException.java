package com.example.studentcrud.exception;

import org.springframework.http.HttpStatus;

public class DatabaseException extends RuntimeException {

    private final HttpStatus httpStatus;

    public DatabaseException(String message) {
        this(message, HttpStatus.INTERNAL_SERVER_ERROR, null);
    }

    public DatabaseException(String message, Throwable cause) {
        this(message, HttpStatus.INTERNAL_SERVER_ERROR, cause);
    }

    public DatabaseException(String message, HttpStatus httpStatus) {
        this(message, httpStatus, null);
    }

    public DatabaseException(String message, HttpStatus httpStatus, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}