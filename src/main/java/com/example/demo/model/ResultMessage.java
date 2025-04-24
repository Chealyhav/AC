package com.example.demo.model;


public class ResultMessage {
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_ERROR = "ERROR";
    public static final String STATUS_FAIL = "FAIL";

    private String message;
    private int code;  // HTTP status code
    private String status;


    public ResultMessage(String message, String code, String status) {
        this.message = message;
        this.code = Integer.parseInt(code);
        this.status = status;
    }
    public ResultMessage() {
         super();
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


}
