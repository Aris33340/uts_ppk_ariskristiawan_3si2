package com.example.uts.controller;

import com.example.uts.model.ResearchProposal;
import com.example.uts.model.Review;
import com.example.uts.payload.ReviewRequest;
import com.example.uts.service.ProposalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proposals") // Prefix untuk semua endpoint di controller ini
@RequiredArgsConstructor
public class ProposalController {

    private final ProposalService proposalService;

    /**
     * Endpoint untuk mengajukan proposal baru.
     * Hanya bisa diakses oleh MAHASISWA atau DOSEN.*
     * Kita menggunakan @RequestParam alih-alih DTO untuk menangani
     * 'multipart/form-data' (file + data) dengan lebih mudah nanti.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('MAHASISWA', 'DOSEN')")
    public ResponseEntity<ResearchProposal> submitProposal(
            @RequestParam("judul") String judul,
            @RequestParam("abstrak") String abstrak
            // TODO: Tambahkan @RequestParam("file") MultipartFile file
    ) {
        ResearchProposal newProposal = proposalService.submitProposal(judul, abstrak);
        return ResponseEntity.status(HttpStatus.CREATED).body(newProposal);
    }

    /**
     * Endpoint untuk melihat daftar proposal.
     * Logikanya (MAHASISWA lihat punya sendiri, REVIEWER lihat PENDING)
     * sudah ditangani di dalam ProposalService.
     */
    @GetMapping
    public ResponseEntity<List<ResearchProposal>> getAllProposals() {
        List<ResearchProposal> proposals = proposalService.getAllProposalsForUser();
        return ResponseEntity.ok(proposals);
    }

    /**
     * Endpoint untuk melihat detail satu proposal.
     * Keamanan (hanya pemilik atau reviewer) ditangani di dalam service.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getProposalById(@PathVariable Long id) {
        try {
            ResearchProposal proposal = proposalService.getProposalById(id);
            return ResponseEntity.ok(proposal);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Endpoint untuk submit review.
     * Hanya bisa diakses oleh REVIEWER.
     */
    @PostMapping("/{id}/review")
    @PreAuthorize("hasRole('REVIEWER')")
    public ResponseEntity<?> submitReview(
            @PathVariable("id") Long proposalId,
            @Valid @RequestBody ReviewRequest reviewRequest
    ) {
        try {
            Review review = proposalService.submitReview(proposalId, reviewRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(review);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
