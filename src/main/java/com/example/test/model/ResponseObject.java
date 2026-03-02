package com.example.test.model;

public class ResponseObject<T>  extends ResultMessage {
    private T data;
    //get and set all and constructors
    public ResponseObject() {
        super();
    }
    public ResponseObject(T data) {
        this.data = data;
    }
    public ResponseObject(T data, ResultMessage resultMessage) {
        super(resultMessage.getMessage(), resultMessage.getCode(), resultMessage.getStatus());
        this.data = data;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "ResponseObject{" +
                "data=" + data +
                '}';
    }
}