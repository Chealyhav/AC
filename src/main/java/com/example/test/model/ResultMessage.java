package com.example.test.model;

public class ResultMessage {
    private String message;
    private String code;
    private String status;

    public ResultMessage() {
        super();
    }

    //get and set all and constructors


    @Override
    public String toString() {
        return "ResultMessage{" +
                "message='" + message + '\'' +
                ", code='" + code + '\'' +
                ", status='" + status + '\'' +
                '}';
    }

    public ResultMessage(String message, String code, String status) {
        this.message = message;
        this.code = code;
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}