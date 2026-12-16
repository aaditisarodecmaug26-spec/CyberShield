package com.cybershield.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cybershield.entity.Complaint;
import com.cybershield.enums.ComplaintStatus;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    // Citizen operations

    List<Complaint> findByCitizenId(Long citizenId);

    Optional<Complaint> findByIdAndCitizenId(Long id, Long citizenId);

    boolean existsByTransactionId(String transactionId);

    long countByCitizenId(Long citizenId);


    // Admin operations

    boolean existsByCategoryId(Long categoryId);

    List<Complaint> findAllByOrderByCreatedAtDesc();

    long countByStatus(ComplaintStatus status);


    // Officer operations

    List<Complaint> findByAssignedOfficerId(Long officerId);

    List<Complaint> findByAssignedOfficerIdOrderByCreatedAtDesc(Long officerId);

}