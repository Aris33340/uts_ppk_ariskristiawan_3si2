package com.example.uts.payload;

import com.example.uts.model.ReviewStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewRequest {
    @NotBlank(message = "Komentar tidak boleh kosong")
    private String komentar;

    @NotNull(message = "Status keputusan tidak boleh kosong")
    private ReviewStatus statusKeputusan; // Akan menerima "APPROVED" atau "REJECTED"
}
