package com.cybershield.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cybershield.entity.Complaint;
import com.cybershield.entity.InvestigationUpdate;
import com.cybershield.entity.User;
import com.cybershield.enums.ComplaintStatus;
import com.cybershield.enums.Role;
import com.cybershield.repository.ComplaintRepository;
import com.cybershield.repository.InvestigationUpdateRepository;
import com.cybershield.repository.UserRepository;

@Service
@Transactional
public class OfficerService {

    private final ComplaintRepository complaintRepository;
    private final InvestigationUpdateRepository updateRepository;
    private final UserRepository userRepository;

    public OfficerService(
            ComplaintRepository complaintRepository,
            InvestigationUpdateRepository updateRepository,
            UserRepository userRepository) {

        this.complaintRepository = complaintRepository;
        this.updateRepository = updateRepository;
        this.userRepository = userRepository;
    }

    // Verify officer using email
    private User getOfficer(String email) {

        User officer = userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() ->
                        new IllegalArgumentException("Officer not found"));

        if (officer.getRole() != Role.OFFICER) {
            throw new IllegalArgumentException("Access denied");
        }

        return officer;
    }

    // Get complaints assigned to the logged-in officer
    @Transactional(readOnly = true)
    public List<Complaint> getAssignedComplaints(String email) {

        User officer = getOfficer(email);

        return complaintRepository
                .findByAssignedOfficerIdOrderByCreatedAtDesc(
                        officer.getId());
    }

    // Get complaint details with ownership verification
    @Transactional(readOnly = true)
    public Complaint getComplaintDetails(
            Long complaintId,
            String email) {

        User officer = getOfficer(email);

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Complaint not found"));

        if (complaint.getAssignedOfficer() == null
                || !complaint.getAssignedOfficer()
                        .getId().equals(officer.getId())) {

            throw new IllegalArgumentException(
                    "You are not authorized to view this complaint.");
        }

        return complaint;
    }

    // Get investigation history
    @Transactional(readOnly = true)
    public List<InvestigationUpdate> getInvestigationUpdates(
            Long complaintId,
            String email) {

        getComplaintDetails(complaintId, email);

        return updateRepository
                .findByComplaintIdOrderByUpdatedAtDesc(complaintId);
    }

    // Update complaint investigation status
    public void updateInvestigation(
            Long complaintId,
            String email,
            ComplaintStatus newStatus,
            String remarks) {

        User officer = getOfficer(email);

        Complaint complaint = getComplaintDetails(complaintId, email);

        if (newStatus == null || remarks == null || remarks.isBlank()) {
            throw new IllegalArgumentException(
                    "Status and investigation remarks are required.");
        }

        if (newStatus == ComplaintStatus.SUBMITTED
                || newStatus == ComplaintStatus.ASSIGNED) {

            throw new IllegalArgumentException(
                    "Invalid investigation status.");
        }

        ComplaintStatus oldStatus = complaint.getStatus();

        complaint.setStatus(newStatus);
        complaintRepository.save(complaint);

        InvestigationUpdate update = new InvestigationUpdate();

        update.setComplaint(complaint);
        update.setUpdatedBy(officer);
        update.setOldStatus(oldStatus);
        update.setNewStatus(newStatus);
        update.setRemarks(remarks.trim());

        updateRepository.save(update);
    }

    // Total assigned complaints
    @Transactional(readOnly = true)
    public long getAssignedComplaintCount(String email) {

        User officer = getOfficer(email);

        return complaintRepository
                .findByAssignedOfficerId(officer.getId())
                .size();
    }

    // Count assigned complaints by status
    @Transactional(readOnly = true)
    public long getComplaintCountByStatus(
            String email,
            ComplaintStatus status) {

        User officer = getOfficer(email);

        return complaintRepository
                .findByAssignedOfficerId(officer.getId())
                .stream()
                .filter(complaint -> complaint.getStatus() == status)
                .count();
    }
}