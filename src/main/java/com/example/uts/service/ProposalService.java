package com.example.uts.service;

import com.example.uts.model.*;
import com.example.uts.payload.ReviewRequest;
import com.example.uts.repository.ResearchProposalRepository;
import com.example.uts.repository.ReviewRepository;
import com.example.uts.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProposalService {

    private final ResearchProposalRepository proposalRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    /**
     * Helper private untuk mendapatkan User yang sedang login
     */
    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User tidak ditemukan"));
    }

    /**
     * Logika untuk POST /api/proposals (Hanya MAHASISWA/DOSEN)
     */
    @Transactional
    public ResearchProposal submitProposal(String judul, String abstrak) {
        User pengaju = getCurrentUser();

        // TODO: Tambahkan logika file upload di sini
        // Untuk saat ini, kita simpan 'filePath' sebagai placeholder
        String placeholderFilePath = "uploads/file_" + System.currentTimeMillis() + ".pdf";

        ResearchProposal proposal = ResearchProposal.builder()
                .judul(judul)
                .abstrak(abstrak)
                .filePath(placeholderFilePath)
                .status(ProposalStatus.PENDING_REVIEW) // Langsung PENDING
                .pengaju(pengaju)
                .build();

        return proposalRepository.save(proposal);
    }

    /**
     * Logika untuk GET /api/proposals
     * Logika berbeda berdasarkan Role
     */
    public List<ResearchProposal> getAllProposalsForUser() {
        User user = getCurrentUser();

        if (user.getRole() == Role.REVIEWER) {
            // Reviewer melihat semua yang PENDING
            return proposalRepository.findByStatus(ProposalStatus.PENDING_REVIEW);
        } else {
            // Mahasiswa/Dosen melihat proposal miliknya saja
            return proposalRepository.findByPengaju(user);
        }
    }

    /**
     * Logika untuk GET /api/proposals/{id}
     */
    public ResearchProposal getProposalById(Long id) {
        User user = getCurrentUser();
        ResearchProposal proposal = proposalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proposal tidak ditemukan"));

        // Keamanan: Cek apakah user ini boleh melihat proposal ini
        // 1. Jika dia REVIEWER, boleh
        // 2. Jika dia pemilik proposal, boleh
        if (user.getRole() == Role.REVIEWER ||
                proposal.getPengaju().getId().equals(user.getId())) {
            return proposal;
        } else {
            // Jika tidak, lempar error akses ditolak
            throw new SecurityException("Anda tidak punya izin mengakses proposal ini");
        }
    }

    /**
     * Logika untuk POST /api/proposals/{id}/review (Hanya REVIEWER)
     */
    @Transactional
    public Review submitReview(Long proposalId, ReviewRequest request) {
        User reviewer = getCurrentUser();
        ResearchProposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new RuntimeException("Proposal tidak ditemukan"));

        // 1. Buat dan simpan review
        Review review = Review.builder()
                .komentar(request.getKomentar())
                .statusKeputusan(request.getStatusKeputusan())
                .proposal(proposal)
                .reviewer(reviewer)
                .build();
        reviewRepository.save(review);

        // 2. Update status proposalnya
        if (request.getStatusKeputusan() == ReviewStatus.APPROVED) {
            proposal.setStatus(ProposalStatus.APPROVED);
        } else {
            proposal.setStatus(ProposalStatus.REJECTED);
        }
        proposalRepository.save(proposal);

        return review;
    }
}
