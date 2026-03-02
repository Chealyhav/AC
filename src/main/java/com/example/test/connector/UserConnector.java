package com.example.test.connector;

import org.springframework.stereotype.Component;


@Component
public class UserConnector {
    public void notifyExternalSystem(String userId, String email) throws InterruptedException {
        // Simulate API call delay
        Thread.sleep(1000);
        System.out.println("External API called for user: " + userId + ", email: " + email);
    }
} 