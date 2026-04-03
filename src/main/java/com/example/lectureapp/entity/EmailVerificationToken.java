package com.example.lectureapp.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data                 // Генерирует геттеры, сеттеры, toString, equals и hashCode
@NoArgsConstructor    // Пустой конструктор (нужен для Hibernate)
@AllArgsConstructor   // Конструктор со всеми полями

public class EmailVerificationToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // первичный ключ (ID)

    private String token;

    @OneToOne(targetEntity = User.class, fetch = FetchType.EAGER)
    @JoinColumn(nullable = false, name = "user_id")
    private User user; // Связь с классом User

    private LocalDateTime expiryDate;

    private Boolean used = false; // По умолчанию токен не использован

}
