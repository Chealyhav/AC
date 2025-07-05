package com.example.demo.exception;

public class UserException extends RuntimeException {
    private String code;
    private String status;

    public UserException(String message, String code, String status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public String getCode() {
        return code;
    }

    public String getStatus() {
        return status;
    }
}