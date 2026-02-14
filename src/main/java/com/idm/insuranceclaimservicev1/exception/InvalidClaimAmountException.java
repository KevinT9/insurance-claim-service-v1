package com.idm.insuranceclaimservicev1.exception;

import java.math.BigDecimal;

public class InvalidClaimAmountException extends RuntimeException {

    public InvalidClaimAmountException(BigDecimal requestedAmount, BigDecimal coverageAmount) {
        super(String.format("Requested amount %.2f exceeds coverage amount %.2f",
                requestedAmount, coverageAmount));
    }

}