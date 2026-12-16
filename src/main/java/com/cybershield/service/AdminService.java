
package com.cybershield.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cybershield.dto.FraudCategoryDto;
import com.cybershield.entity.Complaint;
import com.cybershield.entity.FraudCategory;
import com.cybershield.entity.User;
import com.cybershield.enums.ComplaintStatus;
import com.cybershield.enums.Role;
import com.cybershield.repository.ComplaintRepository;
import com.cybershield.repository.FraudCategoryRepository;
import com.cybershield.repository.UserRepository;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ComplaintRepository complaintRepository;
    private final FraudCategoryRepository categoryRepository;

    public AdminService(
            UserRepository userRepository,
            ComplaintRepository complaintRepository,
            FraudCategoryRepository categoryRepository) {

        this.userRepository = userRepository;
        this.complaintRepository = complaintRepository;
        this.categoryRepository = categoryRepository;
    }

    // Dashboard counts

    public long getTotalUsers() {
        return userRepository.count();
    }

    public long getTotalCitizens() {
        return userRepository.countByRole(Role.CITIZEN);
    }

    public long getTotalOfficers() {
        return userRepository.countByRole(Role.OFFICER);
    }

    public long getTotalComplaints() {
        return complaintRepository.count();
    }

    public long getTotalCategories() {
        return categoryRepository.count();
    }

    // Fetch records

    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getAllOfficers() {
        return userRepository.findAll()
                .stream()
                .filter(user -> user.getRole() == Role.OFFICER)
                .toList();
    }

    public List<FraudCategory> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Add category

    @Transactional
    public void addCategory(FraudCategoryDto dto) {

        String categoryName = dto.getName().trim();

        if (categoryRepository.existsByNameIgnoreCase(categoryName)) {
            throw new IllegalArgumentException(
                    "This fraud category already exists.");
        }

        FraudCategory category = new FraudCategory();

        category.setName(categoryName);
        category.setDescription(dto.getDescription().trim());
        category.setActive(dto.isActive());

        categoryRepository.save(category);
    }

    // Update category

    @Transactional
    public void updateCategory(Long id, FraudCategoryDto dto) {

        FraudCategory category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));

        String categoryName = dto.getName().trim();

        if (categoryRepository.existsByNameIgnoreCase(categoryName)
                && !category.getName().equalsIgnoreCase(categoryName)) {

            throw new IllegalArgumentException(
                    "This fraud category already exists.");
        }

        category.setName(categoryName);
        category.setDescription(dto.getDescription().trim());
        category.setActive(dto.isActive());

        categoryRepository.save(category);
    }

    // Delete category

    @Transactional
    public void deleteCategory(Long id) {

        FraudCategory category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));

        if (complaintRepository.existsByCategoryId(id)) {
            throw new IllegalArgumentException(
                    "Complaints are using this category. Deactivate it instead.");
        }

        categoryRepository.delete(category);
    }

    // Assign officer to complaint

    @Transactional
    public void assignOfficer(Long complaintId, Long officerId) {

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Complaint not found"));

        User officer = userRepository.findById(officerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Officer not found"));

        if (officer.getRole() != Role.OFFICER) {
            throw new IllegalArgumentException(
                    "Selected user is not an officer.");
        }

        complaint.setAssignedOfficer(officer);
        complaint.setStatus(ComplaintStatus.ASSIGNED);

        complaintRepository.save(complaint);
    }
}
