package com.example.lectureapp.repository;

import com.example.lectureapp.entity.EmailVerificationToken;
import com.example.lectureapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {
    // Находим токен в базе по строке из ссылки
    Optional<EmailVerificationToken> findByToken(String token);

    // метод для удаления старых токенов пользователя
    void deleteByUser(User user);
}
