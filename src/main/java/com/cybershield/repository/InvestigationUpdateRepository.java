package com.cybershield.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cybershield.entity.InvestigationUpdate;

@Repository
public interface InvestigationUpdateRepository
        extends JpaRepository<InvestigationUpdate, Long> {

    // Find all investigation updates for a complaint,
    // newest update first
    List<InvestigationUpdate> findByComplaintIdOrderByUpdatedAtDesc(
            Long complaintId);

    // Find updates added by a particular officer
    List<InvestigationUpdate> findByUpdatedById(Long officerId);

}