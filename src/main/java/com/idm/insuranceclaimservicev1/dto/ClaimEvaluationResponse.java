package com.idm.insuranceclaimservicev1.dto;

public record ClaimEvaluationResponse(
        Long claimId,
        String status,
        String message
) {
}

