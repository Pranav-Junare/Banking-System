package com.pranavjunare.Banking_System.controller;

import com.pranavjunare.Banking_System.dto.AuthResponse;
import com.pranavjunare.Banking_System.dto.LoginRequest;
import com.pranavjunare.Banking_System.dto.RegisterRequest;
import com.pranavjunare.Banking_System.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final String adminSignupKey;

    public AuthController(AuthService authService,
                          @Value("${app.auth.admin-signup-key:}") String adminSignupKey) {
        this.authService = authService;
        this.adminSignupKey = adminSignupKey;
    }

    @PostMapping({"/signup", "/register"})
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse signup(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request, "USER");
    }

    @PostMapping("/admin/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse adminSignup(@RequestHeader(value = "X-Admin-Signup-Key", required = false) String key,
                                    @Valid @RequestBody RegisterRequest request) {
        if (adminSignupKey.isBlank() || key == null || !java.security.MessageDigest.isEqual(
                adminSignupKey.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                key.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin signup is disabled or the key is invalid");
        }
        return authService.register(request, "ADMIN");
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request, "USER");
    }

    @PostMapping("/admin/login")
    public AuthResponse adminLogin(@Valid @RequestBody LoginRequest request) {
        return authService.login(request, "ADMIN");
    }
}
