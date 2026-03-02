package com.example.test.connector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Service
public class OtpEmailConnector {

    @Autowired
    private JavaMailSender mailSender;

    public void sendOtp(String email, String otp, String requestId) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Your OTP Code");
        message.setText("Your OTP is: " + otp + "\nRequest ID: " + requestId);
        mailSender.send(message);
    }
}
