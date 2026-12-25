package com.example.demo.service;

import com.example.demo.model.entity.EmailVerificationToken;
import com.example.demo.model.entity.User;
import com.example.demo.repository.EmailVerificationTokenRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final UserRepository userRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final EmailService emailService;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${otp.expiration}")
    private long expiration;

    @Value("${otp.resend-delay}")
    private long resendDelay;

    @Value("${otp.max.attempts}")
    private long maxAttempts;

    @Value("${otp.secret}")
    private String otpSecret;

    @Transactional
    public void resendOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElse(null);

        if (user == null || user.isEmailVerified()) {
            return;
        }

        EmailVerificationToken token = tokenRepository
                .findByUser_Id(user.getId())
                .orElse(null);

        if (token != null) {
            Instant newAllowedTime = token
                    .getCreatedAt()
                    .plusMillis(resendDelay);

            if (Instant.now().isBefore(newAllowedTime)) {
                return;
            }
        }

        createAndSendOtp(user);
    }

    private String generateOtp() {
        int number = secureRandom.nextInt(1_000_000);
        return String.format(Locale.ROOT, "%06d", number);
    }

    private String hashOtp(Long userId, String code) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec key = new SecretKeySpec(
                    otpSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(key);
            String value = userId + ":" + code;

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

    @Transactional
    public void createAndSendOtp(User user) {
        Instant now = Instant.now();

        EmailVerificationToken token = tokenRepository.findByUser_Id(user.getId())
                .orElseGet(EmailVerificationToken::new);

        String code = generateOtp();

        token.setUser(user);
        token.setCodeHash(
                hashOtp(user.getId(), code)
        );
        token.setCreatedAt(now);
        token.setExpiryDate(now.plusMillis(expiration));
        token.setAttempts(0);

        tokenRepository.saveAndFlush(token);

        emailService.sendVerificationEmail(
                user.getEmail(),
                user.getUsername(),
                code
        );
    }

    @Transactional
    public boolean verifyOtp(String email, String code) {
        if (code == null || code.isBlank()) {
            return false;
        }

        User user = userRepository.findByEmail(email)
                .orElse(null);

        if (user == null || user.isEmailVerified()) {
            return false;
        }

        EmailVerificationToken token = tokenRepository
                .findByUser_Id(user.getId())
                .orElse(null);

        if (token == null || token.getCodeHash() == null) {
            return false;
        }

        if (!token.getExpiryDate().isAfter(Instant.now())) {
            return false;
        }

        if (token.getAttempts() >= maxAttempts) {
            return false;
        }

        String receivedHash = hashOtp(
                user.getId(),
                code
        );
        boolean matches = MessageDigest.isEqual(
                receivedHash.getBytes(StandardCharsets.UTF_8),
                token.getCodeHash().getBytes(StandardCharsets.UTF_8)
        );

        if (!matches) {
            token.setAttempts(token.getAttempts() + 1);
            tokenRepository.save(token);

            return false;
        }

        user.setEmailVerified(true);
        userRepository.save(user);
        tokenRepository.delete(token);

        return true;
    }
}