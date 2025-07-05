package com.example.demo.service;

import com.google.code.kaptcha.Producer;
import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CaptchaService {
    
    private static final Logger logger = LoggerFactory.getLogger(CaptchaService.class);
    
    private final Producer kaptchaProducer;
    private final Map<String, CaptchaData> captchaStore = new ConcurrentHashMap<>();
    
    // CAPTCHA configuration constants
    private static final String CAPTCHA_BORDER = "yes";
    private static final String CAPTCHA_BORDER_COLOR = "105,179,90";
    private static final String CAPTCHA_FONT_COLOR = "blue";
    private static final int CAPTCHA_WIDTH = 200;
    private static final int CAPTCHA_HEIGHT = 50;
    private static final int CAPTCHA_FONT_SIZE = 35;
    private static final String CAPTCHA_SESSION_KEY = "captcha";
    private static final int CAPTCHA_TEXT_LENGTH = 6;
    private static final String CAPTCHA_FONT_NAMES = "Arial,Courier";
    private static final int CAPTCHA_CHAR_SPACE = 3;
    private static final String CAPTCHA_BACKGROUND_FROM = "white";
    private static final String CAPTCHA_BACKGROUND_TO = "white";
    private static final String CAPTCHA_CHAR_STRING = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    
    public CaptchaService() {
        this.kaptchaProducer = createKaptchaProducer();
        logger.info("CaptchaService initialized successfully");
    }
    
    /**
     * Creates and configures the Kaptcha producer
     * @return configured Producer instance
     */
    private Producer createKaptchaProducer() {
        DefaultKaptcha kaptcha = new DefaultKaptcha();
        Properties properties = new Properties();
        
        // Configure kaptcha properties
        properties.setProperty("kaptcha.border", CAPTCHA_BORDER);
        properties.setProperty("kaptcha.border.color", CAPTCHA_BORDER_COLOR);
        properties.setProperty("kaptcha.textproducer.font.color", CAPTCHA_FONT_COLOR);
        properties.setProperty("kaptcha.image.width", String.valueOf(CAPTCHA_WIDTH));
        properties.setProperty("kaptcha.image.height", String.valueOf(CAPTCHA_HEIGHT));
        properties.setProperty("kaptcha.textproducer.font.size", String.valueOf(CAPTCHA_FONT_SIZE));
        properties.setProperty("kaptcha.session.key", CAPTCHA_SESSION_KEY);
        properties.setProperty("kaptcha.textproducer.char.length", String.valueOf(CAPTCHA_TEXT_LENGTH));
        properties.setProperty("kaptcha.textproducer.font.names", CAPTCHA_FONT_NAMES);
        properties.setProperty("kaptcha.textproducer.char.space", String.valueOf(CAPTCHA_CHAR_SPACE));
        properties.setProperty("kaptcha.background.clear.from", CAPTCHA_BACKGROUND_FROM);
        properties.setProperty("kaptcha.background.clear.to", CAPTCHA_BACKGROUND_TO);
        properties.setProperty("kaptcha.textproducer.char.string", CAPTCHA_CHAR_STRING);
        
        Config config = new Config(properties);
        kaptcha.setConfig(config);
        
        return kaptcha;
    }
    
    /**
     * Generates a new CAPTCHA with image and session management
     * @return Map containing sessionId and base64 encoded image
     */
    public Map<String, Object> generateCaptcha() {
        try {
            String captchaText = kaptchaProducer.createText();
            BufferedImage captchaImage = kaptchaProducer.createImage(captchaText);
            
            // Convert image to base64
            String base64Image = convertImageToBase64(captchaImage);
            
            // Generate session ID for this captcha
            String sessionId = generateSessionId();
            
            // Store captcha data with timestamp for cleanup
            CaptchaData captchaData = new CaptchaData(captchaText, System.currentTimeMillis());
            captchaStore.put(sessionId, captchaData);
            
            logger.debug("Generated CAPTCHA with session ID: {}", sessionId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("sessionId", sessionId);
            result.put("captchaImage", base64Image);
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error generating CAPTCHA: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate CAPTCHA", e);
        }
    }
    
    /**
     * Validates user input against stored CAPTCHA
     * @param sessionId the session identifier
     * @param userInput the user's input text
     * @return true if validation successful, false otherwise
     */
    public boolean validateCaptcha(String sessionId, String userInput) {
        if (sessionId == null || userInput == null) {
            logger.warn("CAPTCHA validation failed: null sessionId or userInput");
            return false;
        }
        
        CaptchaData captchaData = captchaStore.get(sessionId);
        if (captchaData == null) {
            logger.warn("CAPTCHA validation failed: session not found - {}", sessionId);
            return false;
        }
        
        // Check if CAPTCHA has expired (30 minutes)
        if (isCaptchaExpired(captchaData.getTimestamp())) {
            logger.warn("CAPTCHA validation failed: expired session - {}", sessionId);
            captchaStore.remove(sessionId);
            return false;
        }
        
        boolean isValid = captchaData.getText().equalsIgnoreCase(userInput.trim());
        
        // Remove the captcha from store after validation (successful or not)
        captchaStore.remove(sessionId);
        
        if (isValid) {
            logger.debug("CAPTCHA validation successful for session: {}", sessionId);
        } else {
            logger.warn("CAPTCHA validation failed for session: {} - expected: {}, got: {}", 
                       sessionId, captchaData.getText(), userInput);
        }
        
        return isValid;
    }
    
    /**
     * Get the CAPTCHA text for a given session ID (for debugging purposes)
     * @param sessionId the session ID
     * @return the CAPTCHA text or null if not found
     */
    public String getCaptchaText(String sessionId) {
        if (sessionId == null) {
            return null;
        }
        
        CaptchaData captchaData = captchaStore.get(sessionId);
        return captchaData != null ? captchaData.getText() : null;
    }
    
    /**
     * Converts BufferedImage to base64 encoded string
     * @param image the image to convert
     * @return base64 encoded string with data URL prefix
     */
    private String convertImageToBase64(BufferedImage image) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", baos);
            byte[] imageBytes = baos.toByteArray();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
        } catch (IOException e) {
            logger.error("Failed to convert image to base64: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to convert image to base64", e);
        }
    }
    
    /**
     * Generates a unique session ID for CAPTCHA
     * @return unique session identifier
     */
    private String generateSessionId() {
        return "captcha_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 10000);
    }
    
    /**
     * Checks if CAPTCHA has expired (30 minutes)
     * @param timestamp the creation timestamp
     * @return true if expired, false otherwise
     */
    private boolean isCaptchaExpired(long timestamp) {
        long currentTime = System.currentTimeMillis();
        long expirationTime = 30 * 60 * 1000; // 30 minutes in milliseconds
        return (currentTime - timestamp) > expirationTime;
    }
    
    /**
     * Cleans up expired CAPTCHAs from the store
     * This method can be called periodically via a scheduled task
     */
    public void clearExpiredCaptchas() {
        long currentTime = System.currentTimeMillis();
        captchaStore.entrySet().removeIf(entry -> isCaptchaExpired(entry.getValue().getTimestamp()));
        logger.debug("Cleaned up expired CAPTCHAs");
    }
    
    /**
     * Gets the current number of stored CAPTCHAs
     * @return count of active CAPTCHAs
     */
    public int getActiveCaptchaCount() {
        return captchaStore.size();
    }
    
    /**
     * Inner class to store CAPTCHA data with timestamp
     */
    private static class CaptchaData {
        private final String text;
        private final long timestamp;
        
        public CaptchaData(String text, long timestamp) {
            this.text = text;
            this.timestamp = timestamp;
        }
        
        public String getText() {
            return text;
        }
        
        public long getTimestamp() {
            return timestamp;
        }
    }
} 