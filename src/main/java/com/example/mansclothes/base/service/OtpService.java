package com.example.mansclothes.base.service;

public interface OtpService {

    /**
     * Generate a new OTP, save it to DB, and send it to the user's email
     * @param email the user's email
     */
    void generateAndSendOtp(String email);

    /**
     * Verify the submitted OTP
     * @param email the user's email
     * @param otp the OTP code entered by user
     * @return true if OTP is valid, not expired, and not already verified
     */
    boolean verifyOtp(String email, String otp);

    /**
     * Optional: Cleanup expired OTP records (can be scheduled)
     */
    void cleanupExpiredOtps();
}