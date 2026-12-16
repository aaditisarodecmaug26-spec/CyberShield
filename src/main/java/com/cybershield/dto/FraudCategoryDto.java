package com.cybershield.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FraudCategoryDto {

    @NotBlank(message = "Category name is required")
    @Size(min = 3, max = 100,
          message = "Category name must be between 3 and 100 characters")
    private String name;

    @NotBlank(message = "Description is required")
    @Size(min = 5, max = 500,
          message = "Description must be between 5 and 500 characters")
    private String description;

    private boolean active = true;
}