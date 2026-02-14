package com.idm.insuranceclaimservicev1.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Table(name = "claims")
public class Claim {
    @Id
    private Long id;
    private String policyNumber;
    private LocalDate claimDate;
    private String description;
    private BigDecimal amountRequested;
    private String status; // PENDING, APPROVED, REJECTED
}
