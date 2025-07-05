package com.example.demo.model;

import java.time.LocalDate;

/**
 * Request DTO for DOB and CAPTCHA verification
 */
public class DobCaptchaRequest {
    private int userId;
    private LocalDate dob;
    private String captchaText;
    private String captchaSessionId;

    // Default constructor
    public DobCaptchaRequest() {}

    // Constructor with all fields
    public DobCaptchaRequest(int userId, LocalDate dob, String captchaText, String captchaSessionId) {
        this.userId = userId;
        this.dob = dob;
        this.captchaText = captchaText;
        this.captchaSessionId = captchaSessionId;
    }

    // Getters and setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public String getCaptchaText() {
        return captchaText;
    }

    public void setCaptchaText(String captchaText) {
        this.captchaText = captchaText;
    }

    public String getCaptchaSessionId() {
        return captchaSessionId;
    }

    public void setCaptchaSessionId(String captchaSessionId) {
        this.captchaSessionId = captchaSessionId;
    }

    @Override
    public String toString() {
        return "DobCaptchaRequest{" +
                "userId=" + userId +
                ", dob=" + dob +
                ", captchaText='" + captchaText + '\'' +
                ", captchaSessionId='" + captchaSessionId + '\'' +
                '}';
    }
} 