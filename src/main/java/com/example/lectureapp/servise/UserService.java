package com.example.lectureapp.servise;


import com.example.lectureapp.dto.request.RegisterRequest;
import com.example.lectureapp.entity.EmailVerificationToken;
import com.example.lectureapp.entity.User;
import com.example.lectureapp.repository.EmailVerificationTokenRepository;
import com.example.lectureapp.repository.PasswordResetTokenRepository;
import com.example.lectureapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordResetTokenRepository tokenRepository;
    private final EmailVerificationTokenRepository verificationTokenRepository;

    @Value("${app.token.expiration}")
    private Long tokenExpiration;

    /**
     * Регистрация пользователя + Welcome email
     */
    @Transactional
    public User register(RegisterRequest request) {
        // Проверка дубликатов
        if (userRepository.existsByEmail(request.getEmail()))
            throw new RuntimeException("Email already registered");

        if (userRepository.existsByUsername(request.getUsername()))
            throw new RuntimeException("Username already registered");

        // Создание пользователя
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setEnabled(false);

        user = userRepository.save(user);

        // 1. Генерируем токен
        String token = UUID.randomUUID().toString();

        // 2. Сохраняем токен в БД
        EmailVerificationToken verificationToken = new EmailVerificationToken();
        verificationToken.setToken(token);
        verificationToken.setUser(user);
        verificationToken.setExpiryDate(LocalDateTime.now().plusHours(24));
        verificationToken.setUsed(false);
        verificationTokenRepository.save(verificationToken);

        // 3. Отправляем письмо с токеном
        emailService.sendVerificationEmail(user, token);

        log.info("User registered and verification email sent: {}", user.getEmail());
        return user;

    }

    @Transactional
    public void verifyEmail(String token) {
        // Находим токен
        EmailVerificationToken vToken = verificationTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        // Проверяем: не истек ли и не использован ли?
        if (vToken.getUsed() || vToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token expired or already used");
        }

        // Активируем пользователя
        User user = vToken.getUser();
        user.setEnabled(true);
        userRepository.save(user);

        // Помечаем токен как использованный
        vToken.setUsed(true);
        verificationTokenRepository.save(vToken);

        log.info("User verified: {}", user.getEmail());
    }

    /**
     * Повторная отправка письма верификации
     */
    @Transactional
    public void resendVerificationToken(String email) {
        // 1. Находим пользователя по email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        // 2. Проверяем, не активирован ли он уже
        if (user.isEnabled()) {
            throw new RuntimeException("Account is already verified");
        }
        // 3. Удаляем старые токены
        verificationTokenRepository.deleteByUser(user);

        // 4. Генерируем новый токен
        String newToken = UUID.randomUUID().toString();

        EmailVerificationToken verificationToken = new EmailVerificationToken();
        verificationToken.setToken(newToken);
        verificationToken.setUser(user);
        verificationToken.setExpiryDate(LocalDateTime.now().plusHours(24));
        verificationToken.setUsed(false);
        verificationTokenRepository.save(verificationToken);

        // 5. Отправляем письмо заново
        emailService.sendVerificationEmail(user, newToken);

        log.info("Resent verification email to: {}", email);
    }

}