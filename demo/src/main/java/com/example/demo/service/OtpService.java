package com.example.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${otp.expiration}")
    private long expiration;

    @Value("${otp.resend-delay}")
    private long resendDelay;

    @Value("${otp.max.attempts}")
    private long maxAttempts;

    @Value("${otp.secret}")
    private String otpSecret;

    private String generateOtp() {
        int number = secureRandom.nextInt(1_000_000);
        return String.format(Locale.ROOT, "%06d", number);
    }

    private String hashOtp(Long user_id, String code) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec key = new SecretKeySpec(
                    otpSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(key);
            String value = user_id + ":" + code;

            byte[] hash = mac.doFinal(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Otp hashing failed", e
            );
        }
    }
}