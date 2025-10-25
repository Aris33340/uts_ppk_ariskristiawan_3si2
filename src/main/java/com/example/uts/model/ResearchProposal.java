package com.example.uts.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "research_proposals")
public class ResearchProposal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String judul;

    @Lob // Menandakan 'Large Object', cocok untuk teks panjang
    @Column(nullable = false, columnDefinition = "TEXT")
    private String abstrak;

    // Menyimpan path ke file (misal: "uploads/proposal-123.pdf")
    private String filePath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProposalStatus status;

    @CreationTimestamp // Otomatis diisi saat data dibuat
    private Instant createdAt;

    // --- Relasi Antar Tabel ---

    // Relasi Many-to-One: Banyak proposal dimiliki oleh satu User
    @ManyToOne(fetch = FetchType.LAZY) // LAZY = jangan ambil data user kecuali diminta
    @JoinColumn(name = "pengaju_user_id", nullable = false)
    private User pengaju; // Siapa yang mengajukan

    // Relasi One-to-Many: Satu proposal bisa punya banyak review
    @OneToMany(mappedBy = "proposal", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Review> reviews; // Daftar review untuk proposal ini
}
