package com.cybershield.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cybershield.dto.ComplaintRequestDto;
import com.cybershield.entity.Complaint;
import com.cybershield.entity.FraudCategory;
import com.cybershield.entity.InvestigationUpdate;
import com.cybershield.entity.User;
import com.cybershield.enums.ComplaintStatus;
import com.cybershield.repository.ComplaintRepository;
import com.cybershield.repository.FraudCategoryRepository;
import com.cybershield.repository.InvestigationUpdateRepository;
import com.cybershield.repository.UserRepository;

@Service
@Transactional
public class CitizenService {

    private final ComplaintRepository complaintRepository;
    private final FraudCategoryRepository fraudCategoryRepository;
    private final UserRepository userRepository;
    private final InvestigationUpdateRepository investigationUpdateRepository;

    public CitizenService(
            ComplaintRepository complaintRepository,
            FraudCategoryRepository fraudCategoryRepository,
            UserRepository userRepository,
            InvestigationUpdateRepository investigationUpdateRepository) {

        this.complaintRepository = complaintRepository;
        this.fraudCategoryRepository = fraudCategoryRepository;
        this.userRepository = userRepository;
        this.investigationUpdateRepository = investigationUpdateRepository;
    }

    // Submit a new complaint
    public Complaint submitComplaint(
            ComplaintRequestDto dto,
            Long citizenId) {

        User citizen = userRepository.findById(citizenId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Citizen not found"));

        FraudCategory category = fraudCategoryRepository
                .findById(dto.getCategoryId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid fraud category"));

        if (!category.isActive()) {
            throw new IllegalArgumentException(
                    "This fraud category is currently inactive");
        }

        String transactionId = dto.getTransactionId();

        if (transactionId != null && !transactionId.trim().isEmpty()
                && complaintRepository.existsByTransactionId(transactionId)) {

            throw new IllegalArgumentException(
                    "A complaint with this transaction ID already exists");
        }

        Complaint complaint = new Complaint();

        complaint.setComplaintNumber(
                "CS-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase());

        complaint.setCitizen(citizen);
        complaint.setCategory(category);
        complaint.setDescription(dto.getDescription());
        complaint.setFraudAmount(dto.getFraudAmount());
        complaint.setTransactionId(transactionId);
        complaint.setIncidentDate(dto.getIncidentDate());
        complaint.setStatus(ComplaintStatus.SUBMITTED);

        return complaintRepository.save(complaint);
    }

    // Get complaints submitted by a citizen
    @Transactional(readOnly = true)
    public List<Complaint> getMyComplaints(Long citizenId) {

        return complaintRepository.findByCitizenId(citizenId);
    }

    // Get one complaint belonging to the citizen
    @Transactional(readOnly = true)
    public Complaint getComplaintDetails(
            Long complaintId,
            Long citizenId) {

        return complaintRepository
                .findByIdAndCitizenId(complaintId, citizenId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Complaint not found or access denied"));
    }

    // Get investigation history for a citizen's own complaint
    @Transactional(readOnly = true)
    public List<InvestigationUpdate> getInvestigationUpdates(
            Long complaintId,
            Long citizenId) {

        // First verify that the complaint belongs to this citizen
        getComplaintDetails(complaintId, citizenId);

        return investigationUpdateRepository
                .findByComplaintIdOrderByUpdatedAtDesc(complaintId);
    }

    // Get active fraud categories
    @Transactional(readOnly = true)
    public List<FraudCategory> getActiveCategories() {

        return fraudCategoryRepository.findByActiveTrue();
    }

    // Count citizen complaints
    @Transactional(readOnly = true)
    public long getComplaintCount(Long citizenId) {

        return complaintRepository.countByCitizenId(citizenId);
    }
}