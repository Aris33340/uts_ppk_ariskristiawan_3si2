package com.example.uts.payload;

import com.example.uts.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Username tidak boleh kosong")
    @Size(min = 3, max = 20)
    private String username;

    @NotBlank(message = "Password tidak boleh kosong")
    @Size(min = 6, max = 40)
    private String password;

    @NotBlank(message = "Nama lengkap tidak boleh kosong")
    private String namaLengkap;

    @NotBlank(message = "Email tidak boleh kosong")
    @Email(message = "Format email tidak valid")
    private String email;

    @NotNull(message = "Role tidak boleh kosong")
    private Role role; // Akan menerima "MAHASISWA", "DOSEN", atau "REVIEWER"
}
