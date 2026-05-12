package com.nui.plant.shared;

import org.springframework.http.HttpStatus;

public class DomainException extends RuntimeException {
    private final String code;
    private final HttpStatus status;

    public DomainException(String code, String message, HttpStatus status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public String getCode() { return code; }
    public HttpStatus getStatus() { return status; }

    public static DomainException notFound(String code, String message) { return new DomainException(code, message, HttpStatus.NOT_FOUND); }
    public static DomainException badRequest(String code, String message) { return new DomainException(code, message, HttpStatus.BAD_REQUEST); }
    public static DomainException forbidden(String code, String message) { return new DomainException(code, message, HttpStatus.FORBIDDEN); }
}
