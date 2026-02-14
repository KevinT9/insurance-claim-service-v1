package com.idm.insuranceclaimservicev1.exception;

public class ClaimNotFoundException extends RuntimeException {
    public ClaimNotFoundException(Long claimId) {
        super(String.format("Claim with ID %d not found", claimId));
    }
}