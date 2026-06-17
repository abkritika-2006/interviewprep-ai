package com.interviewprep.controller;

import com.interviewprep.config.JwtUtil;
import com.interviewprep.model.User;
import com.interviewprep.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Data
    static class RegisterRequest {
        @NotBlank
        String name;

        @Email
        @NotBlank
        String email;

        @NotBlank
        String password;
    }

    @Data
    static class LoginRequest {
        @Email
        @NotBlank
        String email;

        @NotBlank
        String password;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {

        if (userRepo.existsByEmail(req.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Email already registered"));
        }

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .build();

        userRepo.save(user);

        String token = jwtUtil.generateToken(user.getEmail());

        return ResponseEntity.ok(
                Map.of(
                        "token", token,
                        "user", Map.of(
                                "id", user.getId(),
                                "name", user.getName(),
                                "email", user.getEmail()
                        )
                )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {

        return userRepo.findByEmail(req.getEmail())
                .filter(u -> passwordEncoder.matches(
                        req.getPassword(),
                        u.getPasswordHash()))
                .map(u -> {
                    String token = jwtUtil.generateToken(u.getEmail());

                    return ResponseEntity.ok(
                            Map.of(
                                    "token", token,
                                    "user", Map.of(
                                            "id", u.getId(),
                                            "name", u.getName(),
                                            "email", u.getEmail()
                                    )
                            )
                    );
                })
                .orElse(
                        ResponseEntity.status(401)
                                .body(Map.of("error", "Invalid credentials"))
                );
    }
}