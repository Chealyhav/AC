package com.example.demo.model;

public class ResponseObjects<T> extends ResultMessage {
    private T object;

    public ResponseObjects(String message, String code, String status, T object) {
        super(message, code, status);
        this.object = object;
    }

    public ResponseObjects(String message, int code, String status, T object) {
        super(message, String.valueOf(code), status);
        this.object = object;
    }

    @Override
    public String toString() {
        return "ResponseObject [object=" + object + ", status=" + getStatus() + ", code=" + getCode() + ", message=" + getMessage() + "]";
    }

    public T getObject() {
        return object;
    }

    public void setObject(T object) {
        this.object = object;
    }

    public int getHttpStatus() {
        return getCode();
    }
}
