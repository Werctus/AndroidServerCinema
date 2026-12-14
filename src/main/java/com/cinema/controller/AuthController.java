package com.cinema.controller;

import com.cinema.dto.request.LoginRequest;
import com.cinema.dto.request.RefreshTokenRequest;
import com.cinema.dto.request.RegisterRequest;
import com.cinema.dto.response.AuthResponse;
import com.cinema.dto.response.UserResponse;
import com.cinema.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @PostMapping("/logout-all")
    public ResponseEntity<AuthResponse> logoutOtherDevices(Authentication authentication) {
        return ResponseEntity.ok(authService.logoutOtherDevices(authentication.getName()));
    }
}
