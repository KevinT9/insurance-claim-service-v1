package com.idm.insuranceclaimservicev1.exception;

public class InvalidPolicyException extends RuntimeException {

    public InvalidPolicyException(String message) {
        super(message);
    }
}