package com.cybershield.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.cybershield.enums.ComplaintStatus;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "complaints")
@Getter
@Setter
@NoArgsConstructor
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String complaintNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citizen_id", nullable = false)
    private User citizen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private FraudCategory category;

    @NotBlank(message = "Complaint description is required")
    @Size(min = 20, max = 2000,
          message = "Description must contain 20 to 2000 characters")
    @Column(nullable = false, length = 2000)
    private String description;

    @NotNull(message = "Fraud amount is required")
    @DecimalMin(value = "0.0", inclusive = false,
                message = "Fraud amount must be greater than zero")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fraudAmount;

    @Column(length = 100)
    private String transactionId;

    @NotNull(message = "Incident date is required")
    private LocalDate incidentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ComplaintStatus status = ComplaintStatus.SUBMITTED;

    private LocalDateTime createdAt;
    
    @OneToMany(mappedBy = "complaint", cascade = CascadeType.ALL)
    private List<InvestigationUpdate> updates = new ArrayList<>();
    

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_officer_id")
    private User assignedOfficer;


    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }
}