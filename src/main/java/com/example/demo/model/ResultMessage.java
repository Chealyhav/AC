package com.example.demo.model;



public class ResultMessage<T> {
    private String message;
    private String code;
    private String status; // SUCCESS or ERROR or FAIL
    private T data;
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
    public T getData() {
        return data;
    }
    public void setData(T data) {
        this.data = data;
    }
    public ResultMessage(String message, String code, String status , T data) {
        this.message = message;
        this.code = code;
        this.status = status;
        this.data = data;
    }


}
