//package com.example.test.service;
//
//import com.example.test.connector.OtpEmailConnector;
//import com.example.test.dao.UserJdbcDao;
//import com.example.test.model.ResponseObject;
//import com.example.test.model.ResultMessage;
//import com.example.test.model.User;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.time.Duration;
//import java.time.Instant;
//import java.time.ZoneId;
//import java.time.format.DateTimeFormatter;
//import java.util.Random;
//import java.util.UUID;
//import java.util.concurrent.CompletableFuture;
//import java.util.concurrent.ConcurrentHashMap;
//
//@Service
//public class UserService {
//
//    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
//
//    @Autowired
//    private UserJdbcDao userJdbcDao;
//
//    @Autowired
//    private OtpEmailConnector otpEmailConnector;
//
//    // Track last OTP sent time for each email
//    private final ConcurrentHashMap<String, Instant> otpSentTimes = new ConcurrentHashMap<>();
//
//    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
//            .withZone(ZoneId.systemDefault());
//
//    public ResponseObject<String> registerUser(String email, String resendOtpTimeStr) {
//        logger.info("Registering user with email: {}", email);
//
//        // Validate email format
//        if (email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
//            logger.warn("Invalid email format: {}", email);
//            return new ResponseObject<>(null, new ResultMessage("Invalid email", "400", "ERROR"));
//        }
//
//        // Validate resendOtpTimeStr: must be present and a positive integer
//        if (resendOtpTimeStr == null || resendOtpTimeStr.trim().isEmpty()) {
//            logger.warn("resendOtpTimeStr is missing");
//            return new ResponseObject<>(null, new ResultMessage("resendOtpTime is required", "400", "ERROR"));
//        }
//
//
//        int cooldown;
//        try {
//            cooldown = Integer.parseInt(resendOtpTimeStr);
//            if (cooldown <= 0) {
//                logger.warn("Invalid cooldown time: {}", cooldown);
//                return new ResponseObject<>(null, new ResultMessage("Invalid resend OTP time (must be positive)", "400", "ERROR"));
//            }
//        } catch (NumberFormatException e) {
//            logger.warn("Invalid resendOtpTimeStr '{}': not a number", resendOtpTimeStr);
//            return new ResponseObject<>(null, new ResultMessage("Invalid resend OTP time format", "400", "ERROR"));
//        }
//
//        Instant now = Instant.now();
//        Instant lastSent = otpSentTimes.get(email);
//        if (lastSent != null) {
//            long elapsed = Duration.between(lastSent, now).getSeconds();
//            logger.info("Last OTP sent at {} ({} seconds ago) for email {}",
//                    formatter.format(lastSent), elapsed, email);
//
//            if (elapsed < cooldown) {
//                long wait = cooldown - elapsed;
//                logger.warn("Cooldown active. User {} must wait {} more seconds before resending OTP", email, wait);
//                return new ResponseObject<>(null,
//                        new ResultMessage("Wait " + wait + " seconds before resend", "429", "ERROR"));
//            }
//        }
//
//        // Generate requestId and OTP
//        String requestId = UUID.randomUUID().toString();
//        String otp = String.format("%06d", new Random().nextInt(1_000_000));
//        logger.info("Generated OTP {} for email {}", otp, email);
//
//        // Save user with requestId, email, and OTP in database
//        ResponseObject<String> saveResult = userJdbcDao.save(email, requestId, otp);
//        if (!"SUCCESS".equals(saveResult.getStatus())) {
//            logger.error("Failed to save user email {} with requestId {}: {}", email, requestId, saveResult.getMessage());
//            return new ResponseObject<>(null, new ResultMessage("Save failed", "500", "ERROR"));
//        }
//
//        otpSentTimes.put(email, now);
//        logger.info("Recording new OTP send time: {} for email {}", formatter.format(now), email);
//
//        // Send OTP asynchronously
//        CompletableFuture.runAsync(() -> {
//            try {
//                otpEmailConnector.sendOtp(email, otp, requestId);
//                logger.info("Sent OTP asynchronously for email {}", email);
//            } catch (Exception e) {
//                logger.error("Async error sending OTP to email {}: {}", email, e.getMessage());
//            }
//        });
//
//        return new ResponseObject<>(requestId, new ResultMessage("Success", "200", "SUCCESS"));
//    }
//
//    public ResponseObject<String> verifyOtp(String requestId, String otp) {
//        logger.info("Verifying OTP for requestId {}", requestId);
//
//        User user = userJdbcDao.findByRequestId(requestId);
//        if (user == null) {
//            logger.warn("User not found for requestId {}", requestId);
//            return new ResponseObject<>(null, new ResultMessage("Not found", "404", "ERROR"));
//        }
//
//        if (user.getOtp() != null && user.getOtp().equals(otp)) {
//            logger.info("OTP verified successfully for requestId {}", requestId);
//            return new ResponseObject<>(null, new ResultMessage("Verified", "200", "SUCCESS"));
//        }
//
//        logger.warn("Invalid OTP attempt for requestId {}", requestId);
//        return new ResponseObject<>(null, new ResultMessage("Invalid OTP", "400", "ERROR"));
//    }
//}
