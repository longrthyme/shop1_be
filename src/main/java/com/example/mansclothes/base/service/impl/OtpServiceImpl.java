package com.example.mansclothes.base.service.impl;

import com.example.mansclothes.base.entity.EmailOtp;
import com.example.mansclothes.base.entity.User;
import com.example.mansclothes.base.repo.EmailOtpRepo;
import com.example.mansclothes.base.repo.UserRepo;

import com.example.mansclothes.base.service.OtpService;
import com.example.mansclothes.utils.EmailSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;
import java.util.Random;

@Service
public class OtpServiceImpl implements OtpService {

    private final EmailOtpRepo emailOtpRepo;
    private final UserRepo userRepo;
    private final EmailSender emailSender;

    private static final int OTP_LENGTH = 6;
    private static final long OTP_EXPIRY_MINUTES = 10; // 10 minutes

    @Autowired
    public OtpServiceImpl(EmailOtpRepo emailOtpRepo, UserRepo userRepo, EmailSender emailSender) {
        this.emailOtpRepo = emailOtpRepo;
        this.userRepo = userRepo;
        this.emailSender = emailSender;
    }

    private String generateOtp() {
        Random random = new Random();
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < OTP_LENGTH; i++) {
            otp.append(random.nextInt(10));
        }
        return otp.toString();
    }

    private Date getExpiryDate() {
        return new Date(System.currentTimeMillis() + OTP_EXPIRY_MINUTES * 60 * 1000);
    }

    @Override
    @Transactional
    public void generateAndSendOtp(String email) {
        Optional<User> userOpt = userRepo.findByEmail(email);

        String otp = generateOtp();

        EmailOtp emailOtp = new EmailOtp();
        emailOtp.setEmail(email);
        emailOtp.setOtp(otp);
        emailOtp.setVerified(false);
        emailOtp.setExpiryDate(getExpiryDate());
        userOpt.ifPresent(emailOtp::setUser);

        emailOtpRepo.save(emailOtp);

        // Send OTP via email
        try {
            emailSender.sendResetPasswordOtp(email, otp);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send OTP email", e);
        }
    }

    @Override
    @Transactional
    public boolean verifyOtp(String email, String otp) {
        Optional<EmailOtp> otpOpt = emailOtpRepo.findTopByEmailOrderByCreatedDateDesc(email);

        if (otpOpt.isEmpty()) {
            return false;
        }

        EmailOtp emailOtp = otpOpt.get();

        if (emailOtp.isVerified()) {
            return false;
        }

        if (emailOtp.getExpiryDate().before(new Date())) {
            return false;
        }

        if (!emailOtp.getOtp().equals(otp)) {
            return false;
        }

        // Mark as verified
        emailOtp.setVerified(true);
        emailOtpRepo.save(emailOtp);

        return true;
    }

    @Override
    @Transactional
    public void cleanupExpiredOtps() {
        emailOtpRepo.deleteByExpiryDateBefore(new Date());
    }
}