package com.idm.insuranceclaimservicev1.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyResponse(
        Long id,
        String policyNumber,
        String customerDocument,
        String type,
        BigDecimal coverageAmount,
        BigDecimal premium,
        LocalDate startDate,
        LocalDate endDate,
        Boolean active
) {}
