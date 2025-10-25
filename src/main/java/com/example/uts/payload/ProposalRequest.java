package com.example.uts.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProposalRequest {
    @NotBlank(message = "Judul tidak boleh kosong")
    private String judul;

    @NotBlank(message = "Abstrak tidak boleh kosong")
    private String abstrak;

    // Nanti kita akan tambahkan file upload, untuk sekarang kita fokus di teks
    // private MultipartFile file;
}
