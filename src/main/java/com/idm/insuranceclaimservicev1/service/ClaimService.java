package com.idm.insuranceclaimservicev1.service;

import com.idm.insuranceclaimservicev1.dto.ClaimEvaluationResponse;
import com.idm.insuranceclaimservicev1.dto.ClaimRequest;
import com.idm.insuranceclaimservicev1.dto.ClaimResponse;
import reactor.core.publisher.Mono;

public interface ClaimService {
    Mono<ClaimResponse> createClaim(ClaimRequest claimRequest);
    Mono<ClaimEvaluationResponse> evaluateClaim(Long claimId);
}
