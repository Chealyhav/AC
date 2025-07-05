package com.example.demo.model;

/**
 * DTO for DOB verification results
 */
public class DobVerificationResult {
    private int resultCode;
    private String resultMessage;
    private String resultStatus;
    private boolean isValid;
    
    // Default constructor
    public DobVerificationResult() {}
    
    // Constructor with all fields
    public DobVerificationResult(int resultCode, String resultMessage, String resultStatus) {
        this.resultCode = resultCode;
        this.resultMessage = resultMessage;
        this.resultStatus = resultStatus;
        this.isValid = "SUCCESS".equalsIgnoreCase(resultStatus);
    }
    
    // Getters and Setters
    public int getResultCode() {
        return resultCode;
    }
    
    public void setResultCode(int resultCode) {
        this.resultCode = resultCode;
    }
    
    public String getResultMessage() {
        return resultMessage;
    }
    
    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }
    
    public String getResultStatus() {
        return resultStatus;
    }
    
    public void setResultStatus(String resultStatus) {
        this.resultStatus = resultStatus;
        this.isValid = "SUCCESS".equalsIgnoreCase(resultStatus);
    }
    
    public boolean isValid() {
        return isValid;
    }
    
    public void setValid(boolean valid) {
        isValid = valid;
    }
    
    @Override
    public String toString() {
        return "DobVerificationResult{" +
                "resultCode=" + resultCode +
                ", resultMessage='" + resultMessage + '\'' +
                ", resultStatus='" + resultStatus + '\'' +
                ", isValid=" + isValid +
                '}';
    }
} 