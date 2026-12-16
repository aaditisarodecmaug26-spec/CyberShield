
package com.cybershield.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import com.cybershield.dto.FraudCategoryDto;
import com.cybershield.service.AdminService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // ================= DASHBOARD =================

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        model.addAttribute("totalUsers", adminService.getTotalUsers());
        model.addAttribute("totalCitizens", adminService.getTotalCitizens());
        model.addAttribute("totalOfficers", adminService.getTotalOfficers());
        model.addAttribute("totalComplaints", adminService.getTotalComplaints());
        model.addAttribute("totalCategories", adminService.getTotalCategories());

        model.addAttribute("complaints", adminService.getAllComplaints());

        return "admin/dashboard";
    }

    // ================= USER MANAGEMENT =================

    @GetMapping("/users")
    public String manageUsers(Model model) {

        model.addAttribute("users", adminService.getAllUsers());

        return "admin/manage-users";
    }

    // ================= CATEGORY MANAGEMENT =================

    // View Categories

    @GetMapping("/categories")
    public String manageCategories(Model model) {

        model.addAttribute("categories", adminService.getAllCategories());
        model.addAttribute("categoryDto", new FraudCategoryDto());

        return "admin/manage-categories";
    }

    // Add Category

    @PostMapping("/categories/add")
    public String addCategory(
            @Valid @ModelAttribute("categoryDto") FraudCategoryDto dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {

            model.addAttribute("categories", adminService.getAllCategories());

            return "admin/manage-categories";
        }

        try {

            adminService.addCategory(dto);

            redirectAttributes.addFlashAttribute(
                    "success", "Fraud category added successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/categories";
    }

    // Update Category

    @PostMapping("/categories/update/{id}")
    public String updateCategory(
            @PathVariable Long id,
            @Valid @ModelAttribute("categoryDto") FraudCategoryDto dto,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {

            redirectAttributes.addFlashAttribute(
                    "error", "Please enter valid category details.");

            return "redirect:/admin/categories";
        }

        try {

            adminService.updateCategory(id, dto);

            redirectAttributes.addFlashAttribute(
                    "success", "Fraud category updated successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/categories";
    }

    // Delete Category

    @PostMapping("/categories/delete/{id}")
    public String deleteCategory(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            adminService.deleteCategory(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Fraud category deleted successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/categories";
    }

    // ================= COMPLAINT MANAGEMENT =================

    @GetMapping("/complaints")
    public String manageComplaints(Model model) {

        model.addAttribute("complaints", adminService.getAllComplaints());
        model.addAttribute("officers", adminService.getAllOfficers());

        return "admin/manage-complaints";
    }

    // Assign Officer

    @PostMapping("/assign-officer")
    public String assignOfficer(
            @RequestParam Long complaintId,
            @RequestParam Long officerId,
            RedirectAttributes redirectAttributes) {

        try {

            adminService.assignOfficer(complaintId, officerId);

            redirectAttributes.addFlashAttribute(
                    "success", "Officer assigned successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/complaints";
    }
}
