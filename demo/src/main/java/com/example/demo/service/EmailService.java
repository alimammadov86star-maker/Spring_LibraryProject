package com.example.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String sender;

    public void sendVerificationEmail(
            String email,
            String usernanme,
            String code
    ) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(sender);
        message.setTo("alimammadov86star@gmail.com");
        message.setSubject("Hi ali");
        message.setText("Hello this is testing. Code will expire in 5 minutes".formatted(usernanme, code));

        mailSender.send(message);
    }
}
