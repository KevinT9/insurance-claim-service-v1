
package com.idm.insuranceclaimservicev1.controller;

import com.idm.insuranceclaimservicev1.dto.ClaimEvaluationResponse;
import com.idm.insuranceclaimservicev1.dto.ClaimRequest;
import com.idm.insuranceclaimservicev1.dto.ClaimResponse;
import com.idm.insuranceclaimservicev1.exception.InvalidPolicyException;
import com.idm.insuranceclaimservicev1.exception.PolicyNotFoundException;
import com.idm.insuranceclaimservicev1.service.ClaimService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@WebFluxTest(ClaimController.class)
@DisplayName("ClaimController Tests")
class ClaimControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private ClaimService claimService;

    @Test
    @DisplayName("POST /api/v1/claims → Should return 201 Created")
    void testCreateClaimHappyPath() {
        // Arrange
        ClaimRequest request = new ClaimRequest("POL-001", "Test claim", new BigDecimal("500.00"));
        ClaimResponse response = new ClaimResponse(1L, "POL-001", LocalDate.now(), "Test claim", new BigDecimal("500.00"), "PENDING");
        when(claimService.createClaim(any(ClaimRequest.class))).thenReturn(Mono.just(response));

        // Act & Assert
        webTestClient.post()
                .uri("/api/v1/claims")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(ClaimResponse.class)
                .isEqualTo(response);
    }

    @Test
    @DisplayName("POST /api/v1/claims/{id}/evaluate → Should return 200 OK")
    void testEvaluateClaimHappyPath() {
        // Arrange
        Long claimId = 1L;
        ClaimEvaluationResponse response = new ClaimEvaluationResponse(claimId, "APPROVED", "Claim approved");
        when(claimService.evaluateClaim(eq(claimId))).thenReturn(Mono.just(response));

        // Act & Assert
        webTestClient.post()
                .uri("/api/v1/claims/{id}/evaluate", claimId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ClaimEvaluationResponse.class)
                .isEqualTo(response);
    }

    @Test
    @DisplayName("POST /api/v1/claims → PolicyNotFoundException should return 404")
    void testCreateClaimPolicyNotFound404() {
        // Arrange
        ClaimRequest request = new ClaimRequest("POL-999", "Test claim", new BigDecimal("500.00"));
        when(claimService.createClaim(any(ClaimRequest.class)))
                .thenReturn(Mono.error(new PolicyNotFoundException("POL-999")));

        // Act & Assert
        webTestClient.post()
                .uri("/api/v1/claims")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST /api/v1/claims → InvalidPolicyException should return 400")
    void testCreateClaimInvalidPolicy400() {
        // Arrange
        ClaimRequest request = new ClaimRequest("POL-001", "Test claim", new BigDecimal("500.00"));
        when(claimService.createClaim(any(ClaimRequest.class)))
                .thenReturn(Mono.error(new InvalidPolicyException("Policy is not active")));

        // Act & Assert
        webTestClient.post()
                .uri("/api/v1/claims")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest();
    }
}