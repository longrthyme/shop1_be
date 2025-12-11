package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.EmailOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmailOtpRepo extends JpaRepository<EmailOtp, Long> {

    // Find the latest OTP for an email (most recent first)
    Optional<EmailOtp> findTopByEmailOrderByCreatedDateDesc(String email);

    // Alternative: find by email and OTP (for verification)
    Optional<EmailOtp> findByEmailAndOtp(String email, String otp);

    // Optional: clean up expired ones (you can call periodically)
    void deleteByExpiryDateBefore(java.util.Date date);
}