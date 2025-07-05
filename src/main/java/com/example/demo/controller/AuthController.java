package com.example.demo.controller;

import com.example.demo.model.CaptchaRegistrationRequest;
import com.example.demo.model.DobCaptchaRequest;
import com.example.demo.model.ResponseObjects;
import com.example.demo.model.User;
import com.example.demo.service.AuthService;
import com.example.demo.service.CaptchaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    private final AuthService authService;
    private final CaptchaService captchaService;

    @Autowired
    public AuthController(AuthService authService, CaptchaService captchaService) {
        this.authService = authService;
        this.captchaService = captchaService;
    }

    // ==================== PAGE RENDERING ENDPOINTS ====================
    
    @GetMapping("/")
    public String index() {
        return "redirect:/auth/login";
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "forgot-password";
    }

    @GetMapping("/verify-otp")
    public String showVerifyOtpPage() {
        return "verify-otp";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage() {
        return "reset-password";
    }

    @GetMapping("/profile")
    public String showProfilePage() {
        return "profile";
    }

    @GetMapping("/dashboard")
    public String showDashboard() {
        return "dashboard";
    }
    
    @GetMapping("/register-captcha")
    public String showCaptchaRegisterPage() {
        return "register-captcha";
    }
    
    @GetMapping("/test-captcha")
    public String showTestCaptchaPage(Model model) {
        try {
            // Generate a new CAPTCHA for testing
            Map<String, Object> captchaData = captchaService.generateCaptcha();
            String sessionId = (String) captchaData.get("sessionId");
            String captchaImage = (String) captchaData.get("captchaImage");
            
            // Get and log the generated CAPTCHA text for debugging
            String generatedText = captchaService.getCaptchaText(sessionId);
            logger.info("Generated CAPTCHA for test page - Session: {}, Text: {}", sessionId, generatedText);
            
            // Add data to model for the view
            model.addAttribute("image", captchaImage);
            model.addAttribute("sessionId", sessionId);
            
            return "test-captcha";
            
        } catch (Exception e) {
            logger.error("Error generating CAPTCHA for test page: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to generate CAPTCHA. Please try again.");
            return "test-captcha";
        }
    }

    // ==================== API ENDPOINTS ====================
    
    @PostMapping("/register")
    @ResponseBody
    public ResponseEntity<ResponseObjects<Object>> register(@RequestBody User user) {
        logger.info("Registration request received for email: {}", user.getEmail());
        ResponseObjects<Object> response = authService.registerUser(user);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @PostMapping("/login")
    @ResponseBody
    public ResponseEntity<ResponseObjects<Object>> login(@RequestBody User user) {
        logger.info("Login request received for email: {}", user.getEmail());
        ResponseObjects<Object> response = authService.loginUser(user);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @PostMapping("/verify-webtoken")
    @ResponseBody
    public ResponseEntity<ResponseObjects<Object>> verifyWebToken(@RequestBody User user) {
        logger.debug("Web token verification request for email: {}", user.getEmail());
        ResponseObjects<Object> response = authService.verifyWebToken(user);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @PostMapping("/generate-otp")
    @ResponseBody
    public ResponseEntity<ResponseObjects<Object>> generateOtp(@RequestBody User user) {
        logger.info("OTP generation request for email: {}", user.getEmail());
        ResponseObjects<Object> response = authService.generateAndSendOtp(user);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @PostMapping("/verify-otp")
    @ResponseBody
    public ResponseEntity<ResponseObjects<Object>> verifyOtp(@RequestBody User user) {
        logger.debug("OTP verification request for requestId: {}", user.getRequestId());
        ResponseObjects<Object> response = authService.verifyOtp(user);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @PostMapping("/forgot-password")
    @ResponseBody
    public ResponseEntity<ResponseObjects<Object>> forgotPassword(@RequestBody User user) {
        logger.info("Forgot password request for email: {}", user.getEmail());
        ResponseObjects<Object> response = authService.forgotPassword(user);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @PostMapping("/reset-password")
    @ResponseBody
    public ResponseEntity<ResponseObjects<Object>> resetPassword(@RequestBody User user) {
        logger.info("Password reset request for requestId: {}", user.getRequestId());
        ResponseObjects<Object> response = authService.resetPassword(user);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @GetMapping("/profile/{id}")
    @ResponseBody
    public ResponseEntity<ResponseObjects<Object>> getProfile(@PathVariable Integer id) {
        logger.debug("Profile request for user ID: {}", id);
        User user = new User();
        user.setId(id);
        ResponseObjects<Object> response = authService.getProfile(user);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @PutMapping("/profile")
    @ResponseBody
    public ResponseEntity<ResponseObjects<Object>> updateProfile(@RequestBody User user) {
        logger.info("Profile update request for user ID: {}", user.getId());
        ResponseObjects<Object> response = authService.updateProfile(user);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @PutMapping("/change-password")
    @ResponseBody
    public ResponseEntity<ResponseObjects<Object>> changePassword(@RequestBody User user) {
        logger.info("Password change request for user ID: {}", user.getId());
        ResponseObjects<Object> response = authService.changePassword(user);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @PostMapping("/logout")
    @ResponseBody
    public ResponseEntity<ResponseObjects<Object>> logout() {
        logger.info("Logout request received");
        ResponseObjects<Object> response = authService.logout();
        return ResponseEntity.ok(response);
    }

    // ==================== CAPTCHA ENDPOINTS ====================
    
    @GetMapping("/generate-captcha")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> generateCaptcha() {
        try {
            logger.debug("CAPTCHA generation request received");
            Map<String, Object> captchaData = captchaService.generateCaptcha();
            return ResponseEntity.ok(captchaData);
        } catch (Exception e) {
            logger.error("Error generating CAPTCHA: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/verify-dob-captcha")
    @ResponseBody
    public ResponseEntity<ResponseObjects<Object>> verifyDobAndCaptcha(@RequestBody DobCaptchaRequest request) {
        try {
            logger.info("DOB and CAPTCHA verification request for user ID: {}", request.getUserId());
            logger.debug("CAPTCHA session: {}, user input: {}", request.getCaptchaSessionId(), request.getCaptchaText());
            
            ResponseObjects<Object> response = authService.verifyRegistrationWithDobAndCaptcha(request);
            
            if (response.getStatus().equals("SUCCESS")) {
                logger.info("DOB and CAPTCHA verification successful for user ID: {}", request.getUserId());
            } else {
                logger.warn("DOB and CAPTCHA verification failed for user ID: {} - {}", 
                           request.getUserId(), response.getMessage());
            }
            
            return ResponseEntity.status(response.getHttpStatus()).body(response);
            
        } catch (Exception e) {
            logger.error("Error during DOB and CAPTCHA verification: {}", e.getMessage(), e);
            ResponseObjects<Object> errorResponse = new ResponseObjects<>(
                "System error during verification", 500, "ERROR", null);
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    // ==================== DEPRECATED ENDPOINTS ====================
    
    /*
    @PostMapping("/register-captcha")
    @ResponseBody
    public ResponseEntity<ResponseObjects<Object>> registerWithCaptcha(@RequestBody CaptchaRegistrationRequest request) {
        ResponseObjects<Object> response = authService.registerWithCaptcha(request);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }
    */
}