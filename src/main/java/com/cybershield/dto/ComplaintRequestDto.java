package com.cybershield.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.PastOrPresent;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class ComplaintRequestDto {

    @NotNull(message = "Please select a fraud category")
    private Long categoryId;

    @NotBlank(message = "Please enter complaint description")
    @Size(min = 20, max = 2000,
          message = "Description must be between 20 and 2000 characters")
    private String description;

    @NotNull(message = "Please enter fraud amount")
    @DecimalMin(value = "0.0", inclusive = false,
                message = "Fraud amount must be greater than zero")
    private BigDecimal fraudAmount;

    @Size(max = 100)
    private String transactionId;

    @NotNull(message = "Please select incident date")
    @PastOrPresent(message = "Incident date cannot be in the future")
    private LocalDate incidentDate;
}