package com.idm.insuranceclaimservicev1.exception;

public class PolicyNotFoundException extends RuntimeException {
    public PolicyNotFoundException(String policyNumber) {
        super(String.format("Policy with number %s not found", policyNumber));
    }
}