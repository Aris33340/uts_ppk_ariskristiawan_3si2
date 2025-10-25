package com.example.uts.service;

import com.example.uts.model.User;
import com.example.uts.payload.AuthResponse;
import com.example.uts.payload.LoginRequest;
import com.example.uts.payload.RegisterRequest;
import com.example.uts.repository.UserRepository;
import com.example.uts.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder; // Dari ApplicationConfig
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager; // Dari ApplicationConfig

    /**
     * Logika untuk Registrasi Pengguna Baru
     */
    public String register(RegisterRequest request) {
        // 1. Cek apakah username sudah ada
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Error: Username sudah terdaftar!");
        }

        // 2. Cek apakah email sudah ada
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Error: Email sudah terdaftar!");
        }

        // 3. Buat objek User baru
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword())) // Hash password
                .email(request.getEmail())
                .namaLengkap(request.getNamaLengkap())
                .role(request.getRole())
                .build();

        // 4. Simpan ke database
        userRepository.save(user);

        return "User registered successfully!";
    }

    /**
     * Logika untuk Login Pengguna
     */
    public AuthResponse login(LoginRequest request) {
        // 1. Otentikasi pengguna menggunakan AuthenticationManager
        // Spring Security akan otomatis memanggil UserDetailsService & PasswordEncoder
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        // 2. Jika sukses, simpan data autentikasi di SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 3. Ambil data User yang sudah terotentikasi
        User user = (User) authentication.getPrincipal();

        // 4. Buat JWT token
        String jwtToken = jwtService.generateToken(user);

        // 5. Kembalikan token ke controller
        return AuthResponse.builder()
                .token(jwtToken)
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }
}
