package com.example.uts.controller;

import com.example.uts.payload.AuthResponse;
import com.example.uts.payload.LoginRequest;
import com.example.uts.payload.RegisterRequest;
import com.example.uts.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth") // Prefix untuk semua endpoint di controller ini
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Endpoint untuk Registrasi Pengguna Baru
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        // @Valid akan memicu validasi (Contoh: @NotBlank) di DTO
        try {
            String response = authService.register(registerRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            // Menangkap error jika username/email sudah ada
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * Endpoint untuk Login Pengguna
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        AuthResponse authResponse = authService.login(loginRequest);
        return ResponseEntity.ok(authResponse);
    }
}
