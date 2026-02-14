package com.idm.insuranceclaimservicev1.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ClaimResponse(
        Long id,
        String policyNumber,
        LocalDate claimDate,
        String description,
        BigDecimal amountRequested,
        String status
) {
}
