package com.cybershield.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import com.cybershield.dto.InvestigationUpdateDto;
import com.cybershield.enums.ComplaintStatus;
import com.cybershield.service.OfficerService;

@Controller
@RequestMapping("/officer")
public class OfficerController {

    private final OfficerService officerService;

    public OfficerController(OfficerService officerService) {
        this.officerService = officerService;
    }

    // Officer dashboard
    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {

        String email = principal.getName();

        model.addAttribute(
                "totalAssigned",
                officerService.getAssignedComplaintCount(email));

        model.addAttribute(
                "underInvestigation",
                officerService.getComplaintCountByStatus(
                        email, ComplaintStatus.UNDER_INVESTIGATION));

        model.addAttribute(
                "resolved",
                officerService.getComplaintCountByStatus(
                        email, ComplaintStatus.RESOLVED));

        model.addAttribute(
                "complaints",
                officerService.getAssignedComplaints(email));

        return "officer/dashboard";
    }

    // View assigned complaints
    @GetMapping("/complaints")
    public String assignedComplaints(
            Principal principal,
            Model model) {

        model.addAttribute(
                "complaints",
                officerService.getAssignedComplaints(
                        principal.getName()));

        return "officer/assigned-complaints";
    }

    // View complaint details
    @GetMapping("/complaint/{id}")
    public String complaintDetails(
            @PathVariable Long id,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            String email = principal.getName();

            model.addAttribute(
                    "complaint",
                    officerService.getComplaintDetails(id, email));

            model.addAttribute(
                    "updates",
                    officerService.getInvestigationUpdates(id, email));

            model.addAttribute(
                    "updateDto",
                    new InvestigationUpdateDto());

            model.addAttribute(
                    "statuses",
                    ComplaintStatus.values());

            return "officer/complaint-details";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/officer/complaints";
        }
    }

    // Update investigation
    @PostMapping("/complaint/{id}/update")
    public String updateInvestigation(
            @PathVariable Long id,
            @Valid @ModelAttribute("updateDto")
            InvestigationUpdateDto dto,
            BindingResult result,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Please enter valid investigation remarks.");

            return "redirect:/officer/complaint/" + id;
        }

        try {

            officerService.updateInvestigation(
                    id,
                    principal.getName(),
                    dto.getNewStatus(),
                    dto.getRemarks());

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Investigation updated successfully.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/officer/complaint/" + id;
    }
}