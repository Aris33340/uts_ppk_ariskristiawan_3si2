package com.example.uts.service;

import com.example.uts.model.User;
import com.example.uts.payload.ChangePasswordRequest;
import com.example.uts.payload.UpdateProfileRequest;
import com.example.uts.payload.UserProfileResponse;
import com.example.uts.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Helper private untuk mendapatkan User yang sedang login
     */
    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User tidak ditemukan"));
    }

    /**
     * Logika untuk GET /api/users/me
     */
    public UserProfileResponse getMyProfile() {
        User user = getCurrentUser();
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .namaLengkap(user.getNamaLengkap())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    /**
     * Logika untuk PUT /api/users/me (Edit Profil)
     */
    @Transactional // Memastikan data konsisten jika ada error
    public UserProfileResponse updateMyProfile(UpdateProfileRequest request) {
        User user = getCurrentUser();

        // Cek apakah email baru sudah dipakai user lain
        if (!user.getEmail().equals(request.getEmail()) &&
                userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Error: Email sudah terdaftar!");
        }

        user.setNamaLengkap(request.getNamaLengkap());
        user.setEmail(request.getEmail());

        User updatedUser = userRepository.save(user);

        return UserProfileResponse.builder()
                .id(updatedUser.getId())
                .username(updatedUser.getUsername())
                .namaLengkap(updatedUser.getNamaLengkap())
                .email(updatedUser.getEmail())
                .role(updatedUser.getRole())
                .build();
    }

    /**
     * Logika untuk PUT /api/users/change-password
     */
    @Transactional
    public String changeMyPassword(ChangePasswordRequest request) {
        User user = getCurrentUser();

        // 1. Cek apakah password lama cocok
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Password lama salah");
        }

        // 2. Hash dan simpan password baru
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        return "Password berhasil diubah";
    }

    /**
     * Logika untuk DELETE /api/users/me
     */
    @Transactional
    public String deleteMyAccount() {
        User user = getCurrentUser();
        userRepository.delete(user);
        return "Akun berhasil dihapus";
    }
}
