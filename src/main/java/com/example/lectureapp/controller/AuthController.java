package com.example.lectureapp.controller;

import com.example.lectureapp.dto.request.RegisterRequest;
import com.example.lectureapp.entity.User;
import com.example.lectureapp.servise.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    /**
     * Registration + Welcome email
     */
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("User registered successfully! Check your email: " + user.getEmail());
    }

    /**
     * GET /api/auth/verify?token=X - Активация аккаунта
     */
    @GetMapping("/verify")
    public ResponseEntity<String> verify(@RequestParam("token") String token) {
        userService.verifyEmail(token);
        return ResponseEntity.ok("Account activated successfully! You can now login.");
    }

    /**
     * POST /api/auth/resend-verify - Повторная отправка verification email
     */
    @PostMapping("/resend-verify")
    public ResponseEntity<String> resendVerification(@RequestParam("email") String email) {
        userService.resendVerificationToken(email);
        return ResponseEntity.ok("New verification email sent to: " + email);
    }
}
