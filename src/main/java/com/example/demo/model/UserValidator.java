package com.example.demo.model;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Utility class for user data validation
 */
public class UserValidator {
    
    // Validation patterns
    private static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@(.+)$";
    private static final String PHONE_PATTERN = "^\\d{10}$";
    private static final String PASSWORD_PATTERN = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$";
    private static final String OTP_PATTERN = "^\\d{6}$";
    
    // Validation methods
    public static void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (!Pattern.matches(EMAIL_PATTERN, email)) {
            throw new IllegalArgumentException("Valid email format is required");
        }
    }
    
    public static void validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        if (!Pattern.matches(PHONE_PATTERN, phone)) {
            throw new IllegalArgumentException("Valid 10-digit phone number is required");
        }
    }
    
    public static void validatePassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (!Pattern.matches(PASSWORD_PATTERN, password)) {
            throw new IllegalArgumentException("Password must be at least 8 characters long and contain uppercase, lowercase, number and special character");
        }
    }
    
    public static void validateOtp(String otp) {
        if (otp == null || otp.trim().isEmpty()) {
            throw new IllegalArgumentException("OTP is required");
        }
        if (!Pattern.matches(OTP_PATTERN, otp)) {
            throw new IllegalArgumentException("Valid 6-digit OTP is required");
        }
    }
    
    public static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (name.trim().length() < 2) {
            throw new IllegalArgumentException("Name must be at least 2 characters long");
        }
    }
    
    public static void validateUserId(int userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("Valid user ID is required");
        }
    }
    
    public static void validateDob(LocalDate dob) {
        if (dob == null) {
            throw new IllegalArgumentException("Date of birth is required");
        }
        
        LocalDate now = LocalDate.now();
        
        // Validate DOB is not in the future
        if (dob.isAfter(now)) {
            throw new IllegalArgumentException("Date of birth cannot be in the future");
        }
        
        // Validate DOB is reasonable (not too old)
        if (dob.isBefore(now.minusYears(150))) {
            throw new IllegalArgumentException("Date of birth appears to be invalid");
        }
        
        // Validate minimum age (e.g., 13 years old)
        if (dob.isAfter(now.minusYears(13))) {
            throw new IllegalArgumentException("User must be at least 13 years old");
        }
    }
    
    /**
     * Validate DOB for verification purposes (without age restrictions)
     * This is used when verifying DOB against stored data, not for registration
     */
    public static void validateDobForVerification(LocalDate dob) {
        if (dob == null) {
            throw new IllegalArgumentException("Date of birth is required");
        }
        
        LocalDate now = LocalDate.now();
        
        // Validate DOB is not in the future
        if (dob.isAfter(now)) {
            throw new IllegalArgumentException("Date of birth cannot be in the future");
        }
        
        // Validate DOB is reasonable (not too old)
        if (dob.isBefore(now.minusYears(150))) {
            throw new IllegalArgumentException("Date of birth appears to be invalid");
        }
    }
    
    public static void validateCaptchaData(String captchaText, String captchaSessionId) {
        if (captchaText == null || captchaText.trim().isEmpty()) {
            throw new IllegalArgumentException("CAPTCHA text is required");
        }
        
        if (captchaSessionId == null || captchaSessionId.trim().isEmpty()) {
            throw new IllegalArgumentException("CAPTCHA session ID is required");
        }
    }
    
    public static void validateRequestId(String requestId) {
        if (requestId == null || requestId.trim().isEmpty()) {
            throw new IllegalArgumentException("Request ID is required");
        }
    }
    
    /**
     * Calculate age from date of birth
     * @param dob Date of birth
     * @return Age in years
     */
    public static int calculateAge(LocalDate dob) {
        if (dob == null) {
            return 0;
        }
        return LocalDate.now().getYear() - dob.getYear();
    }
    
    /**
     * Check if user is adult (18+ years old)
     * @param dob Date of birth
     * @return true if user is adult
     */
    public static boolean isAdult(LocalDate dob) {
        return calculateAge(dob) >= 18;
    }

    public static String validate(User user) {
        if (user == null) {
            return "User data cannot be null";
        }

        try {
            validateName(user.getName());
            validateDob(LocalDate.parse(user.getDob()));
            validatePhone(user.getPhone());
            validateEmail(user.getEmail());
            validatePassword(user.getPassword());
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }

        return "success";
    }


}
