package com.example.lectureapp.servise;

import com.example.lectureapp.entity.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.UnsupportedEncodingException;
import java.util.concurrent.CompletableFuture;

/**
 * Сервис для отправки почты
 * Все методы асинхронные для улучшения производительности
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    @Value("${app.mail.from}")
    private String fromEmail;

    @Value("${app.mail.from-name}")
    private String fromName;

    @Value("${app.base-url}")
    private String baseUrl;

    /**
     * Welcome Email при регистрации
     */
    @Async("emailTaskExecutor")
    public CompletableFuture<Void> sendWelcomeEmail(User user) {
        log.info("Sending welcome email to {}", user.getEmail());

        try {
            Context context = new Context();
            context.setVariable("username", user.getUsername());
            context.setVariable("email", user.getEmail());
            context.setVariable("baseUrl", baseUrl);

            String htmlContent = templateEngine.process("email/welcome", context);

            sendHtmlEmail(
                    user.getEmail(),
                    "Welcome to Email System!",
                    htmlContent
            );

            log.info("Welcome email sent to {}", user.getEmail());
            return CompletableFuture.completedFuture(null);

        } catch (Exception e) {
            log.error("Failed to send welcome email to {}", user.getEmail(), e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Password Reset Email with token
     */
    @Async("emailTaskExecutor")
    public CompletableFuture<Void> sendPasswordResetEmail(User user, String token) {
        log.info("Sending password reset email to {}", user.getEmail());

        try {
            String resetUrl = baseUrl + "/api/auth/reset-password?token=" + token;

            Context context = new Context();
            context.setVariable("username", user.getUsername());
            context.setVariable("resetUrl", resetUrl);
            context.setVariable("expiryHours", 1);

            String htmlContent = templateEngine.process("email/password-reset", context);

            sendHtmlEmail(
                    user.getEmail(),
                    "Password Reset Request",
                    htmlContent
            );

            log.info("Password reset email sent to {}", user.getEmail());
            return CompletableFuture.completedFuture(null);

        } catch (Exception e) {
            log.error("Failed to send password reset email to {}", user.getEmail(), e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Вспомогательный метод для отправки Html email
     */
    private void sendHtmlEmail(String to, String subject, String htmlContent)
            throws MessagingException, UnsupportedEncodingException {

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail, fromName);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);

        mailSender.send(message);
    }
// Verification Email с ссылкой активации (1)
    @Async("emailTaskExecutor")
    public CompletableFuture<Void> sendVerificationEmail(User user, String token) {
        log.info("Sending verification email to {}", user.getEmail());

        try {

            String verifyUrl = baseUrl + "/api/auth/verify?token=" + token;

            Context context = new Context();
            context.setVariable("username", user.getUsername());
            context.setVariable("verifyUrl", verifyUrl);
            context.setVariable("expiryHours", 24);

            // Используем шаблон email/verification.html
            String htmlContent = templateEngine.process("email/verification", context);

            sendHtmlEmail(
                    user.getEmail(),
                    "Please verify your email address",
                    htmlContent
            );
            log.info("Verification email sent to {}", user.getEmail());
            return CompletableFuture.completedFuture(null);

        } catch (Exception e) {
            log.error("Failed to send verification email to {}", user.getEmail(), e);
            return CompletableFuture.failedFuture(e);
        }
    }
}
