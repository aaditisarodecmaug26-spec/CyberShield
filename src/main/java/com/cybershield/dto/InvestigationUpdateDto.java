package com.cybershield.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.cybershield.enums.ComplaintStatus;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class InvestigationUpdateDto {

    @NotNull(message = "Please select a complaint status")
    private ComplaintStatus newStatus;

    @NotBlank(message = "Investigation remarks are required")
    @Size(min = 5, max = 1000,
          message = "Remarks must contain 5 to 1000 characters")
    private String remarks;
}