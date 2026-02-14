package com.idm.insuranceclaimservicev1.service.impl;

import com.idm.insuranceclaimservicev1.client.PolicyClient;
import com.idm.insuranceclaimservicev1.dto.ClaimEvaluationResponse;
import com.idm.insuranceclaimservicev1.dto.ClaimRequest;
import com.idm.insuranceclaimservicev1.dto.ClaimResponse;
import com.idm.insuranceclaimservicev1.dto.PolicyResponse;
import com.idm.insuranceclaimservicev1.entity.Claim;
import com.idm.insuranceclaimservicev1.exception.ClaimNotFoundException;
import com.idm.insuranceclaimservicev1.exception.InvalidPolicyException;
import com.idm.insuranceclaimservicev1.exception.PolicyNotFoundException;
import com.idm.insuranceclaimservicev1.mapper.ClaimMapper;
import com.idm.insuranceclaimservicev1.repository.ClaimRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClaimServiceImpl Tests")
class ClaimServiceImplTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private PolicyClient policyClient;

    @Mock
    private ClaimMapper claimMapper;

    @InjectMocks
    private ClaimServiceImpl claimService;

    private ClaimRequest claimRequest;
    private ClaimResponse claimResponse;
    private PolicyResponse policyResponse;
    private Claim claim;

    @BeforeEach
    void setUp() {
        String policyNumber = "POL-001";
        Long claimId = 1L;
        BigDecimal amount = new BigDecimal("500.00");
        BigDecimal coverageAmount = new BigDecimal("1000.00");

        claimRequest = new ClaimRequest(policyNumber, "Test claim", amount);
        claimResponse = new ClaimResponse(claimId, policyNumber, LocalDate.now(), "Test claim", amount, "PENDING");
        policyResponse = new PolicyResponse(
                1L, policyNumber, "12345678", "AUTO", coverageAmount,
                new BigDecimal("100.00"), LocalDate.now(), LocalDate.now().plusYears(1), true
        );
        claim = createClaim(claimId, policyNumber, amount, "PENDING");
    }

    @Test
    @DisplayName("Should create claim successfully")
    void testCreateClaimSuccess() {
        when(policyClient.getPolicy(claimRequest.policyNumber())).thenReturn(Mono.just(policyResponse));
        when(claimMapper.toEntity(claimRequest, "PENDING")).thenReturn(claim);
        when(claimRepository.save(claim)).thenReturn(Mono.just(claim));
        when(claimMapper.toResponse(claim)).thenReturn(claimResponse);

        StepVerifier.create(claimService.createClaim(claimRequest))
                .expectNext(claimResponse)
                .verifyComplete();
    }

    @Test
    @DisplayName("Should throw PolicyNotFoundException when policy not found")
    void testCreateClaimPolicyNotFound() {
        when(policyClient.getPolicy(claimRequest.policyNumber())).thenReturn(Mono.empty());

        StepVerifier.create(claimService.createClaim(claimRequest))
                .expectError(PolicyNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Should throw InvalidPolicyException when policy not active")
    void testCreateClaimPolicyNotActive() {
        PolicyResponse inactivePolicty = new PolicyResponse(
                1L, claimRequest.policyNumber(), "12345678", "AUTO", new BigDecimal("1000.00"),
                new BigDecimal("100.00"), LocalDate.now(), LocalDate.now().plusYears(1), false
        );
        when(policyClient.getPolicy(claimRequest.policyNumber())).thenReturn(Mono.just(inactivePolicty));

        StepVerifier.create(claimService.createClaim(claimRequest))
                .expectError(InvalidPolicyException.class)
                .verify();
    }

    @Test
    @DisplayName("Should throw ClaimNotFoundException when claim not found")
    void testEvaluateClaimNotFound() {
        Long claimId = 999L;
        when(claimRepository.findById(claimId)).thenReturn(Mono.empty());

        StepVerifier.create(claimService.evaluateClaim(claimId))
                .expectError(ClaimNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Should reject claim when amount exceeds coverage")
    void testEvaluateClaimAmountExceedsCoverage() {
        Claim largeClaim = createClaim(claim.getId(), claim.getPolicyNumber(), new BigDecimal("1500.00"), "PENDING");
        Claim rejectedClaim = createClaim(largeClaim.getId(), largeClaim.getPolicyNumber(), largeClaim.getAmountRequested(), "REJECTED");
        ClaimEvaluationResponse rejectionResponse = new ClaimEvaluationResponse(largeClaim.getId(), "REJECTED", "Requested amount is greater than policy coverage");

        when(claimRepository.findById(largeClaim.getId())).thenReturn(Mono.just(largeClaim));
        when(policyClient.getPolicy(largeClaim.getPolicyNumber())).thenReturn(Mono.just(policyResponse));
        when(claimRepository.save(any(Claim.class))).thenReturn(Mono.just(rejectedClaim));

        StepVerifier.create(claimService.evaluateClaim(largeClaim.getId()))
                .expectNext(rejectionResponse)
                .verifyComplete();
    }

    private Claim createClaim(Long id, String policyNumber, BigDecimal amount, String status) {
        Claim claim = new Claim();
        claim.setId(id);
        claim.setPolicyNumber(policyNumber);
        claim.setClaimDate(LocalDate.now());
        claim.setDescription("Test claim");
        claim.setAmountRequested(amount);
        claim.setStatus(status);
        return claim;
    }
}