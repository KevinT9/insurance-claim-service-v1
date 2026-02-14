package com.idm.insuranceclaimservicev1.service.impl;

import com.idm.insuranceclaimservicev1.client.PolicyClient;
import com.idm.insuranceclaimservicev1.dto.ClaimEvaluationResponse;
import com.idm.insuranceclaimservicev1.dto.ClaimRequest;
import com.idm.insuranceclaimservicev1.dto.ClaimResponse;
import com.idm.insuranceclaimservicev1.exception.ClaimNotFoundException;
import com.idm.insuranceclaimservicev1.exception.InvalidClaimAmountException;
import com.idm.insuranceclaimservicev1.exception.InvalidPolicyException;
import com.idm.insuranceclaimservicev1.exception.PolicyNotFoundException;
import com.idm.insuranceclaimservicev1.mapper.ClaimMapper;
import com.idm.insuranceclaimservicev1.repository.ClaimRepository;
import com.idm.insuranceclaimservicev1.service.ClaimService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Service
@Slf4j
public class ClaimServiceImpl implements ClaimService {
    private final ClaimRepository claimRepository;
    private final PolicyClient policyClient;
    private final ClaimMapper claimMapper;

    public ClaimServiceImpl(ClaimRepository claimRepository, PolicyClient policyClient, ClaimMapper claimMapper) {
        this.claimRepository = claimRepository;
        this.policyClient = policyClient;
        this.claimMapper = claimMapper;
    }


    @Override
    public Mono<ClaimResponse> createClaim(ClaimRequest claimRequest) {
        return policyClient.getPolicy(claimRequest.policyNumber())
                .switchIfEmpty(Mono.error(new PolicyNotFoundException(claimRequest.policyNumber())))
                .flatMap(policyResponse -> {
                    log.info("Policy response: {}", policyResponse);
                    if (!policyResponse.active()) {
                        return Mono.error(new InvalidPolicyException("Policy is not active"));
                    }

                    if (claimRequest.amountRequested().compareTo(policyResponse.coverageAmount()) > 0) {
                        return Mono.error(new InvalidClaimAmountException(
                                claimRequest.amountRequested(), policyResponse.coverageAmount()
                        ));
                    }

                    return claimRepository.save(claimMapper.toEntity(claimRequest, "PENDING"));
                })
                .map(claimMapper::toResponse);
    }

    @Override
    public Mono<ClaimEvaluationResponse> evaluateClaim(Long claimId) {

        return claimRepository.findById(claimId)
                .switchIfEmpty(Mono.error(new ClaimNotFoundException(claimId)))
                .flatMap(claim ->
                        policyClient.getPolicy(claim.getPolicyNumber())
                                .switchIfEmpty(Mono.error(new PolicyNotFoundException(claim.getPolicyNumber())))
                                .flatMap(policyResponse -> {
                                    String newStatus;
                                    String message;

                                    if (!policyResponse.active()) {
                                        newStatus = "REJECTED";
                                        message = "Policy is not active";
                                    } else if (claim.getAmountRequested().compareTo(policyResponse.coverageAmount()) > 0) {
                                        newStatus = "REJECTED";
                                        message = "Requested amount is greater than policy coverage";
                                    } else if (claim.getAmountRequested().compareTo(policyResponse.coverageAmount().multiply(new BigDecimal("0.30"))) <= 0) {
                                        newStatus = "APPROVED";
                                        message = "Claim approved";
                                    } else {
                                        newStatus = "PENDING";
                                        message = "Claim pending";
                                    }

                                    claim.setStatus(newStatus);

                                    return claimRepository.save(claim)
                                            .map(savedClaim -> new ClaimEvaluationResponse(
                                                    savedClaim.getId(),
                                                    savedClaim.getStatus(),
                                                    message
                                            ));
                                })
                );
    }
}
