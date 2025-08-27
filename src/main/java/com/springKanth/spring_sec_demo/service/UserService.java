package com.springKanth.spring_sec_demo.service;

import com.springKanth.spring_sec_demo.dao.UserRepo;
import com.springKanth.spring_sec_demo.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {

    @Autowired
    private UserRepo repo;
    //For the below encoder object we can create it as a bean in security config class or we can do as below
    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public boolean existsByUsername(String username) {
        return repo.findByUsername(username) != null;
    }

    public boolean existsByEmail(String email) {
        return repo.findByEmail(email) != null;
    }

    public User savUser(User user) {
        user.setPassword("{bcrypt}" + encoder.encode(user.getPassword()));
        System.out.println(user.getPassword());
        return repo.save(user);

    }

    private final ConcurrentHashMap<String, OtpDetails> otpCache = new ConcurrentHashMap<>();

    // DTO class to hold OTP and expiry
    private static class OtpDetails {
        String otp;
        LocalDateTime expiry;

        OtpDetails(String otp, LocalDateTime expiry) {
            this.otp = otp;
            this.expiry = expiry;
        }
    }

    public boolean sendOtp(String email, String mobileNumber) {
        // Generate OTP, e.g., 6-digit random number
        String generatedOtp = String.valueOf((int) ((Math.random() * 900000) + 100000));
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(5);

        // Store OTPs in cache indexed by email (could also include mobile)
        otpCache.put(email, new OtpDetails(generatedOtp, expiryTime));
        // For simplicity, storing only by email; you can expand as needed

        // TODO: Integrate with email & SMS service to send OTP
        System.out.println("OTP for email/mobile: " + generatedOtp);

        // Return true if sent successfully
        return true;
    }

    public boolean verifyOtp(String email, String userOtp) {
        OtpDetails otpDetails = otpCache.get(email);
        if (otpDetails == null) {
            return false;
        }

        // Check expiry
        if (otpDetails.expiry.isBefore(LocalDateTime.now())) {
            otpCache.remove(email);
            return false;
        }

        // Check OTP match
        if (otpDetails.otp.equals(userOtp)) {
            otpCache.remove(email);
            return true;
        }

        return false;
    }

    // Existing method to save user (with password hashing as appropriate)
//    public User savUser(User user) {
//        // hash password logic here
//        // save user via repository
//        return new User(); // placeholder
//    }


}
