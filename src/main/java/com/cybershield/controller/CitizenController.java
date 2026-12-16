package com.cybershield.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import com.cybershield.dto.ComplaintRequestDto;
import com.cybershield.entity.User;
import com.cybershield.repository.UserRepository;
import com.cybershield.service.CitizenService;

@Controller
@RequestMapping("/citizen")
public class CitizenController {

    private final CitizenService citizenService;
    private final UserRepository userRepository;

    public CitizenController(
            CitizenService citizenService,
            UserRepository userRepository) {

        this.citizenService = citizenService;
        this.userRepository = userRepository;
    }

    // Get currently logged-in citizen
    private User getLoggedInCitizen(Principal principal) {

        return userRepository.findByEmail(
                principal.getName().toLowerCase()
        ).orElseThrow(() ->
                new IllegalArgumentException("Citizen not found"));
    }

    // ==============================
    // CITIZEN DASHBOARD
    // ==============================

    @GetMapping("/dashboard")
    public String dashboard(
            Principal principal,
            Model model) {

        User citizen = getLoggedInCitizen(principal);

        model.addAttribute("citizen", citizen);

        long count = citizenService.getComplaintCount(
                citizen.getId()
        );

        model.addAttribute("complaintCount", count);
        model.addAttribute("totalComplaints", count);

        model.addAttribute(
                "complaints",
                citizenService.getMyComplaints(citizen.getId())
        );

        model.addAttribute(
                "categories",
                citizenService.getActiveCategories()
        );

        return "citizen/dashboard";
    }

    // ==============================
    // DISPLAY COMPLAINT FORM
    // ==============================

    @GetMapping("/complaint/new")
    public String showComplaintForm(Model model) {

        model.addAttribute(
                "complaintRequestDto",
                new ComplaintRequestDto()
        );

        model.addAttribute(
                "categories",
                citizenService.getActiveCategories()
        );

        return "citizen/submit-complaint";
    }

    // ==============================
    // SUBMIT COMPLAINT
    // ==============================

    @PostMapping("/complaint/submit")
    public String submitComplaint(

            @Valid @ModelAttribute("complaintRequestDto")
            ComplaintRequestDto dto,

            BindingResult result,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Validate form fields
        if (result.hasErrors()) {

            model.addAttribute(
                    "categories",
                    citizenService.getActiveCategories()
            );

            return "citizen/submit-complaint";
        }

        try {

            User citizen = getLoggedInCitizen(principal);

            citizenService.submitComplaint(
                    dto,
                    citizen.getId()
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Your complaint has been submitted successfully."
            );

            return "redirect:/citizen/my-complaints";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            model.addAttribute(
                    "categories",
                    citizenService.getActiveCategories()
            );

            return "citizen/submit-complaint";
        }
    }

    // ==============================
    // VIEW MY COMPLAINTS
    // ==============================

    @GetMapping("/my-complaints")
    public String myComplaints(
            Principal principal,
            Model model) {

        User citizen = getLoggedInCitizen(principal);

        model.addAttribute(
                "complaints",
                citizenService.getMyComplaints(citizen.getId())
        );

        return "citizen/my-complaints";
    }

    // ==============================
    // VIEW COMPLAINT DETAILS
    // ==============================

    @GetMapping("/complaint/{id}")
    public String complaintDetails(

            @PathVariable Long id,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            User citizen = getLoggedInCitizen(principal);

            // Fetch complaint details
            model.addAttribute(
                    "complaint",
                    citizenService.getComplaintDetails(
                            id,
                            citizen.getId()
                    )
            );

            // Fetch investigation history
            model.addAttribute(
                    "updates",
                    citizenService.getInvestigationUpdates(
                            id,
                            citizen.getId()
                    )
            );

            return "citizen/complaint-details";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/citizen/my-complaints";
        }
    }
}