package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender emailSender;

    public void sendOtpEmail(String to, String otp, String requestId) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Your OTP Verification Code");
        message.setText(String.format(
            "Your OTP verification code is: %s\n\n" +
            "This code will expire in 10 minutes.\n" +
            "Request ID: %s\n\n" +
            "If you didn't request this code, please ignore this email.",
            otp,
            requestId
        ));
        
        emailSender.send(message);
    }
} 