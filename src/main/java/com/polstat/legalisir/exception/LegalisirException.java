package com.polstat.legalisir.exception;

import org.springframework.http.HttpStatus;

public class LegalisirException extends RuntimeException {
    private HttpStatus status;
    private String message;

    public LegalisirException(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    @Override
    public String getMessage() {
        return message;
    }
}