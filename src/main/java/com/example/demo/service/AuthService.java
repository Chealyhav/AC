package com.example.demo.service;

import com.example.demo.dao.AuthDao;
import com.example.demo.model.CaptchaRegistrationRequest;
import com.example.demo.model.DobVerificationResult;
import com.example.demo.model.ResponseObjects;
import com.example.demo.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;
import com.example.demo.model.DobCaptchaRequest;
import com.example.demo.model.UserValidator;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    
    private final AuthDao authDao;
    private final CaptchaService captchaService;

    // Date format constants
    private static final String DATE_PATTERN = "dd-MM-yyyy";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyyMMddHHmmss");
    private static final SimpleDateFormat INPUT_DATE_FORMAT = new SimpleDateFormat(DATE_PATTERN);
    private static final Random RANDOM = new Random();

    @Autowired
    public AuthService(AuthDao authDao, CaptchaService captchaService) {
        this.authDao = authDao;
        this.captchaService = captchaService;
    }

    // ==================== USER REGISTRATION & AUTHENTICATION ====================

    /**
     * Registers a new user with validation
     * @param user the user to register
     * @return ResponseObjects with registration result
     */
    public ResponseObjects<Object> registerUser(User user) {
        try {
            logger.info("Processing user registration for email: {}", user.getEmail());
            
            validateRegistrationUser(user);
            
            // Convert date string to Date object
            Date dob = parseDate(user.getDob());
            user.setDob(String.valueOf(dob));
            user.setCreatedAt(new Date());
            user.setUpdatedAt(new Date());
            user.setStatus("ACTIVE");
            
            ResponseObjects<Object> response = authDao.registerUser(user);
            logger.info("User registration completed for email: {} - Status: {}", 
                       user.getEmail(), response.getStatus());
            
            return response;
            
        } catch (IllegalArgumentException e) {
            logger.warn("User registration validation failed: {}", e.getMessage());
            return new ResponseObjects<>("ERROR", e.getMessage(), null, 400);
        } catch (ParseException e) {
            logger.warn("User registration date parsing failed: {}", e.getMessage());
            return new ResponseObjects<>("ERROR", "Invalid date format. Please use dd-MM-yyyy", null, 400);
        } catch (Exception e) {
            logger.error("User registration failed: {}", e.getMessage(), e);
            return new ResponseObjects<>("ERROR", "Registration failed", null, 500);
        }
    }

    /**
     * Authenticates user login
     * @param user the user credentials
     * @return ResponseObjects with login result and token
     */
    public ResponseObjects<Object> loginUser(User user) {
        try {
            logger.info("Processing user login for email: {}", user.getEmail());
            
            validateLoginUser(user);
            ResponseObjects<Object> response = authDao.loginUser(user);
            
            if (response.getStatus().equals("SUCCESS")) {
                String token = generateToken();
                response.setMessage(token);
                logger.info("User login successful for email: {}", user.getEmail());
            } else {
                logger.warn("User login failed for email: {} - {}", user.getEmail(), response.getMessage());
            }
            
            return response;
            
        } catch (IllegalArgumentException e) {
            logger.warn("User login validation failed: {}", e.getMessage());
            return new ResponseObjects<>("ERROR", e.getMessage(), null, 400);
        } catch (Exception e) {
            logger.error("User login failed: {}", e.getMessage(), e);
            return new ResponseObjects<>("ERROR", "Login failed", null, 500);
        }
    }

    // ==================== TOKEN & OTP MANAGEMENT ====================

    /**
     * Verifies web token for user
     * @param user the user with token
     * @return ResponseObjects with verification result
     */
    public ResponseObjects<Object> verifyWebToken(User user) {
        try {
            logger.debug("Verifying web token for email: {}", user.getEmail());
            
            validateWebTokenUser(user);
            return authDao.verifyWebToken(user);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Web token validation failed: {}", e.getMessage());
            return new ResponseObjects<>("ERROR", e.getMessage(), null, 400);
        } catch (Exception e) {
            logger.error("Web token verification failed: {}", e.getMessage(), e);
            return new ResponseObjects<>("ERROR", "Token verification failed", null, 500);
        }
    }

    /**
     * Generates and sends OTP to user
     * @param user the user to send OTP to
     * @return ResponseObjects with OTP generation result
     */
    public ResponseObjects<Object> generateAndSendOtp(User user) {
        try {
            logger.info("Generating OTP for requestId: {}", user.getRequestId());
            
            validateOtpUser(user);
            String otp = generateOtp();
            user.setOtp(otp);
            user.setRequestId(generateRequestId());
            
            ResponseObjects<Object> response = authDao.generateAndSendOtp(user);
            logger.info("OTP generation completed for requestId: {} - Status: {}", 
                       user.getRequestId(), response.getStatus());
            
            return response;
            
        } catch (IllegalArgumentException e) {
            logger.warn("OTP generation validation failed: {}", e.getMessage());
            return new ResponseObjects<>("ERROR", e.getMessage(), null, 400);
        } catch (Exception e) {
            logger.error("OTP generation failed: {}", e.getMessage(), e);
            return new ResponseObjects<>("ERROR", "OTP generation failed", null, 500);
        }
    }

    /**
     * Verifies OTP provided by user
     * @param user the user with OTP
     * @return ResponseObjects with verification result
     */
    public ResponseObjects<Object> verifyOtp(User user) {
        try {
            logger.debug("Verifying OTP for requestId: {}", user.getRequestId());
            
            validateOtpVerification(user);
            ResponseObjects<Object> response = authDao.verifyOtp(user);
            
            if (response.getStatus().equals("SUCCESS")) {
                logger.info("OTP verification successful for requestId: {}", user.getRequestId());
            } else {
                logger.warn("OTP verification failed for requestId: {} - {}", 
                           user.getRequestId(), response.getMessage());
            }
            
            return response;
            
        } catch (IllegalArgumentException e) {
            logger.warn("OTP verification validation failed: {}", e.getMessage());
            return new ResponseObjects<>("ERROR", e.getMessage(), null, 400);
        } catch (Exception e) {
            logger.error("OTP verification failed: {}", e.getMessage(), e);
            return new ResponseObjects<>("ERROR", "OTP verification failed", null, 500);
        }
    }

    // ==================== PASSWORD MANAGEMENT ====================

    /**
     * Initiates password reset process
     * @param user the user requesting password reset
     * @return ResponseObjects with reset initiation result
     */
    public ResponseObjects<Object> forgotPassword(User user) {
        try {
            logger.info("Processing forgot password for email: {}", user.getEmail());
            
            validateForgotPassword(user);
            ResponseObjects<Object> verifyResponse = authDao.verifyWebToken(user);
            
            if (verifyResponse.getStatus().equals("SUCCESS")) {
                User verifiedUser = (User) verifyResponse.getObject();
                user.setRequestId(verifiedUser.getRequestId());
                return generateAndSendOtp(user);
            }
            
            logger.warn("Forgot password failed for email: {} - {}", user.getEmail(), verifyResponse.getMessage());
            return verifyResponse;
            
        } catch (IllegalArgumentException e) {
            logger.warn("Forgot password validation failed: {}", e.getMessage());
            return new ResponseObjects<>("ERROR", e.getMessage(), null, 400);
        } catch (Exception e) {
            logger.error("Forgot password failed: {}", e.getMessage(), e);
            return new ResponseObjects<>("ERROR", "Password reset failed", null, 500);
        }
    }

    /**
     * Resets user password after OTP verification
     * @param user the user with new password
     * @return ResponseObjects with reset result
     */
    public ResponseObjects<Object> resetPassword(User user) {
        try {
            logger.info("Processing password reset for requestId: {}", user.getRequestId());
            
            validateResetPassword(user);
            ResponseObjects<Object> verifyResponse = verifyOtp(user);
            
            if (verifyResponse.getStatus().equals("SUCCESS")) {
                ResponseObjects<Object> response = authDao.resetPassword(user);
                logger.info("Password reset completed for requestId: {} - Status: {}", 
                           user.getRequestId(), response.getStatus());
                return response;
            }
            
            logger.warn("Password reset failed for requestId: {} - {}", 
                       user.getRequestId(), verifyResponse.getMessage());
            return verifyResponse;
            
        } catch (IllegalArgumentException e) {
            logger.warn("Password reset validation failed: {}", e.getMessage());
            return new ResponseObjects<>("ERROR", e.getMessage(), null, 400);
        } catch (Exception e) {
            logger.error("Password reset failed: {}", e.getMessage(), e);
            return new ResponseObjects<>("ERROR", "Password reset failed", null, 500);
        }
    }

    /**
     * Changes user password
     * @param user the user with new password
     * @return ResponseObjects with change result
     */
    public ResponseObjects<Object> changePassword(User user) {
        try {
            logger.info("Processing password change for user ID: {}", user.getId());
            
            validatePasswordChange(user);
            ResponseObjects<Object> response = authDao.changePassword(user);
            
            if (response.getStatus().equals("SUCCESS")) {
                logger.info("Password change successful for user ID: {}", user.getId());
            } else {
                logger.warn("Password change failed for user ID: {} - {}", user.getId(), response.getMessage());
            }
            
            return response;
            
        } catch (IllegalArgumentException e) {
            logger.warn("Password change validation failed: {}", e.getMessage());
            return new ResponseObjects<>("ERROR", e.getMessage(), null, 400);
        } catch (Exception e) {
            logger.error("Password change failed: {}", e.getMessage(), e);
            return new ResponseObjects<>("ERROR", "Password change failed", null, 500);
        }
    }

    // ==================== USER PROFILE MANAGEMENT ====================

    /**
     * Logs out user
     * @return ResponseObjects with logout result
     */
    public ResponseObjects<Object> logout() {
        try {
            logger.info("User logout processed");
            return new ResponseObjects<>("SUCCESS", "Logged out successfully", null, 200);
        } catch (Exception e) {
            logger.error("Logout failed: {}", e.getMessage(), e);
            return new ResponseObjects<>("ERROR", "Logout failed", null, 500);
        }
    }

    /**
     * Gets user profile
     * @param user the user to get profile for
     * @return ResponseObjects with profile data
     */
    public ResponseObjects<Object> getProfile(User user) {
        try {
            logger.debug("Getting profile for user ID: {}", user.getId());
            return authDao.getProfile(user);
        } catch (Exception e) {
            logger.error("Failed to get profile for user ID {}: {}", user.getId(), e.getMessage(), e);
            return new ResponseObjects<>("ERROR", "Failed to get profile", null, 500);
        }
    }

    /**
     * Updates user profile
     * @param user the user with updated profile data
     * @return ResponseObjects with update result
     */
    public ResponseObjects<Object> updateProfile(User user) {
        try {
            logger.info("Processing profile update for user ID: {}", user.getId());
            
            validateProfileUpdate(user);
            user.setUpdatedAt(new Date());
            
            ResponseObjects<Object> response = authDao.updateProfile(user);
            
            if (response.getStatus().equals("SUCCESS")) {
                logger.info("Profile update successful for user ID: {}", user.getId());
            } else {
                logger.warn("Profile update failed for user ID: {} - {}", user.getId(), response.getMessage());
            }
            
            return response;
            
        } catch (IllegalArgumentException e) {
            logger.warn("Profile update validation failed: {}", e.getMessage());
            return new ResponseObjects<>("ERROR", e.getMessage(), null, 400);
        } catch (Exception e) {
            logger.error("Profile update failed: {}", e.getMessage(), e);
            return new ResponseObjects<>("ERROR", "Profile update failed", null, 500);
        }
    }

    // ==================== CAPTCHA & DOB VERIFICATION ====================

    /**
     * Verifies user registration with DOB and CAPTCHA
     * @param request DobCaptchaRequest containing verification data
     * @return ResponseObjects with verification result
     */
    public ResponseObjects<Object> verifyRegistrationWithDobAndCaptcha(DobCaptchaRequest request) {
        try {
            logger.info("Processing DOB and CAPTCHA verification for user ID: {}", request.getUserId());
            
            // Step 1: Validate input parameters
            validateDobCaptchaRequest(request);
            
            // Step 2: Validate DOB using stored procedure
            ResponseObjects<Object> dobResult = authDao.verifyDobByUserId(request.getUserId(), request.getDob());
            
            if (!"SUCCESS".equals(dobResult.getStatus())) {
                logger.warn("DOB verification failed for user ID: {} - {}", 
                           request.getUserId(), dobResult.getMessage());
                return new ResponseObjects<>(dobResult.getMessage(), 400, "ERROR", null);
            }
            
            // Step 3: Validate CAPTCHA
            boolean isCaptchaValid = captchaService.validateCaptcha(request.getCaptchaSessionId(), request.getCaptchaText());
            if (!isCaptchaValid) {
                logger.warn("CAPTCHA validation failed for user ID: {} - session: {}", 
                           request.getUserId(), request.getCaptchaSessionId());
                return new ResponseObjects<>("Invalid CAPTCHA. Please try again.", 400, "ERROR", null);
            }

            // Step 4: Both validations passed - return success
            logger.info("DOB and CAPTCHA verification successful for user ID: {}", request.getUserId());
            return new ResponseObjects<>("DOB and CAPTCHA verification successful", 200, "SUCCESS", dobResult.getObject());

        } catch (IllegalArgumentException e) {
            logger.warn("DOB and CAPTCHA validation failed: {}", e.getMessage());
            return new ResponseObjects<>(e.getMessage(), 400, "ERROR", null);
        } catch (Exception e) {
            logger.error("System error during DOB and CAPTCHA verification: {}", e.getMessage(), e);
            return new ResponseObjects<>("System error during verification: " + e.getMessage(), 500, "ERROR", null);
        }
    }

    // ==================== VALIDATION METHODS ====================

    private void validateRegistrationUser(User user) {
        if (user == null) throw new IllegalArgumentException("User data is required");
        UserValidator.validateName(user.getName());
        UserValidator.validateEmail(user.getEmail());
        UserValidator.validatePhone(user.getPhone());
        UserValidator.validatePassword(user.getPassword());
        
        if (user.getDob() == null) 
            throw new IllegalArgumentException("Date of birth is required");
    }

    private void validateLoginUser(User user) {
        if (user == null) throw new IllegalArgumentException("User data is required");
        UserValidator.validateEmail(user.getEmail());
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) 
            throw new IllegalArgumentException("Password is required");
    }

    private void validateWebTokenUser(User user) {
        if (user == null) throw new IllegalArgumentException("User data is required");
        UserValidator.validateEmail(user.getEmail());
        UserValidator.validatePhone(user.getPhone());
    }

    private void validateOtpUser(User user) {
        if (user == null) throw new IllegalArgumentException("User data is required");
        UserValidator.validateRequestId(user.getRequestId());
    }

    private void validateOtpVerification(User user) {
        if (user == null) throw new IllegalArgumentException("User data is required");
        UserValidator.validateRequestId(user.getRequestId());
        UserValidator.validateOtp(user.getOtp());
    }

    private void validateForgotPassword(User user) {
        if (user == null) throw new IllegalArgumentException("User data is required");
        UserValidator.validateEmail(user.getEmail());
        UserValidator.validatePhone(user.getPhone());
    }

    private void validateResetPassword(User user) {
        if (user == null) throw new IllegalArgumentException("User data is required");
        UserValidator.validateRequestId(user.getRequestId());
        UserValidator.validatePassword(user.getPassword());
    }

    private void validateProfileUpdate(User user) {
        if (user == null) throw new IllegalArgumentException("User data is required");
        UserValidator.validateName(user.getName());
        UserValidator.validatePhone(user.getPhone());
        if (user.getDob() == null) 
            throw new IllegalArgumentException("Date of birth is required");
    }

    private void validatePasswordChange(User user) {
        if (user == null) throw new IllegalArgumentException("User data is required");
        // Add specific password change validation if needed
    }

    private void validateDobCaptchaRequest(DobCaptchaRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request data is required");
        }
        
        UserValidator.validateUserId(request.getUserId());
        UserValidator.validateDobForVerification(request.getDob());
        UserValidator.validateCaptchaData(request.getCaptchaText(), request.getCaptchaSessionId());
    }

    // ==================== UTILITY METHODS ====================

    private String generateRequestId() {
        return DATE_FORMAT.format(new Date()) + String.format("%04d", RANDOM.nextInt(10000));
    }

    private String generateOtp() {
        return String.format("%06d", RANDOM.nextInt(1000000));
    }

    private String generateToken() {
        return DATE_FORMAT.format(new Date()) + String.format("%08d", RANDOM.nextInt(100000000));
    }

    private Date parseDate(String dateStr) throws ParseException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Date is required");
        }
        try {
            return INPUT_DATE_FORMAT.parse(dateStr);
        } catch (ParseException e) {
            throw new ParseException("Invalid date format. Please use dd-MM-yyyy", 0);
        }
    }
}