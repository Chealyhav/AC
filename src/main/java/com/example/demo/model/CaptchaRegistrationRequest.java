package com.example.demo.model;

import java.util.Date;

public class CaptchaRegistrationRequest {
    private String name;
    private String email;
    private String phone;
    private String dob;
    private String address;
    private String password;
    private String captchaText;
    private String captchaSessionId;
    private String username; // Added username field for DOB verification
    
    // Default constructor
    public CaptchaRegistrationRequest() {}
    
    // Constructor with all fields
    public CaptchaRegistrationRequest(String name, String email, String phone, String dob, 
                                    String address, String password, String captchaText, String captchaSessionId) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.dob = dob;
        this.address = address;
        this.password = password;
        this.captchaText = captchaText;
        this.captchaSessionId = captchaSessionId;
    }
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getDob() {
        return dob;
    }
    
    public void setDob(String dob) {
        this.dob = dob;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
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
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    // Convert to User object
    public User toUser() {
        User user = new User();
        user.setName(this.name);
        user.setEmail(this.email);
        user.setPhone(this.phone);
        user.setDob(this.dob);
        user.setAddress(this.address);
        user.setPassword(this.password);
        return user;
    }
    
    @Override
    public String toString() {
        return "CaptchaRegistrationRequest{" +
                "name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", dob='" + dob + '\'' +
                ", address='" + address + '\'' +
                ", password='" + password + '\'' +
                ", captchaText='" + captchaText + '\'' +
                ", captchaSessionId='" + captchaSessionId + '\'' +
                '}';
    }
} 