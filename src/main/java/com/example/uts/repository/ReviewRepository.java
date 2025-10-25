package com.example.uts.repository;

import com.example.uts.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    // Tidak perlu metode kustom untuk saat ini.
    // JpaRepository sudah menyediakan semua yang kita butuhkan.
}
