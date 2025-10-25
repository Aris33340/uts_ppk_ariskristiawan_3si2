package com.example.uts.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String komentar;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReviewStatus statusKeputusan; // APPROVED atau REJECTED

    // --- Relasi Antar Tabel ---

    // Relasi Many-to-One: Banyak review untuk satu proposal
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proposal_id", nullable = false)
    private ResearchProposal proposal;

    // Relasi Many-to-One: Banyak review diberikan oleh satu reviewer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_user_id", nullable = false)
    private User reviewer;
}
