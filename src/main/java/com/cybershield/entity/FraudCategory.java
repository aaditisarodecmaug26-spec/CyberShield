package com.cybershield.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "fraud_categories")
@Getter
@Setter
@NoArgsConstructor
public class FraudCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Category Name
    @NotBlank(message = "Category name is required")
    @Size(min = 3, max = 100,
          message = "Category name must contain 3 to 100 characters")
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    // Category Description
    @NotBlank(message = "Description is required")
    @Size(min = 5, max = 500,
          message = "Description must contain 5 to 500 characters")
    @Column(length = 500)
    private String description;

    // Category Active Status
    @Column(nullable = false)
    private boolean active = true;
}