package com.example.uts.controller;

import com.example.uts.payload.ChangePasswordRequest;
import com.example.uts.payload.UpdateProfileRequest;
import com.example.uts.payload.UserProfileResponse;
import com.example.uts.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users") // Prefix untuk semua endpoint di controller ini
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Endpoint untuk mendapatkan profil user yang sedang login
     */
    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMyProfile() {
        UserProfileResponse profile = userService.getMyProfile();
        return ResponseEntity.ok(profile);
    }

    /**
     * Endpoint untuk mengedit profil user yang sedang login
     */
    @PutMapping("/me")
    public ResponseEntity<?> updateMyProfile(@Valid @RequestBody UpdateProfileRequest request) {
        try {
            UserProfileResponse updatedProfile = userService.updateMyProfile(request);
            return ResponseEntity.ok(updatedProfile);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * Endpoint untuk ganti password
     */
    @PutMapping("/change-password")
    public ResponseEntity<String> changeMyPassword(@Valid @RequestBody ChangePasswordRequest request) {
        try {
            String message = userService.changeMyPassword(request);
            return ResponseEntity.ok(message);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * Endpoint untuk hapus akun
     */
    @DeleteMapping("/me")
    public ResponseEntity<String> deleteMyAccount() {
        String message = userService.deleteMyAccount();
        return ResponseEntity.ok(message);
    }
}
