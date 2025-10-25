package com.example.uts.repository;

import com.example.uts.model.ProposalStatus;
import com.example.uts.model.ResearchProposal;
import com.example.uts.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResearchProposalRepository extends JpaRepository<ResearchProposal, Long> {

    // Metode ini akan kita gunakan untuk:
    // 1. Role MAHASISWA/DOSEN: Melihat daftar proposal yang mereka ajukan.
    // "SELECT * FROM research_proposals WHERE pengaju_user_id = ?"
    List<ResearchProposal> findByPengaju(User pengaju);

    // Metode ini akan kita gunakan untuk:
    // 1. Role REVIEWER: Melihat semua proposal yang statusnya PENDING_REVIEW.
    // "SELECT * FROM research_proposals WHERE status = ?"
    List<ResearchProposal> findByStatus(ProposalStatus status);

}
