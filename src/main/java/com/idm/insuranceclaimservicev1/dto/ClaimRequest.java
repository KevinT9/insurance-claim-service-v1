package com.idm.insuranceclaimservicev1.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ClaimRequest(

        @NotBlank(message = "Policy number is mandatory")
        String policyNumber,

        @NotBlank(message = "Description is mandatory")
        String description,

        @NotNull(message = "Amount requested is mandatory")
        @Positive(message = "Amount requested must be positive")
        BigDecimal amountRequested
) {
}

