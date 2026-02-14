package com.idm.insuranceclaimservicev1.controller;

import com.idm.insuranceclaimservicev1.dto.ClaimEvaluationResponse;
import com.idm.insuranceclaimservicev1.dto.ClaimRequest;
import com.idm.insuranceclaimservicev1.dto.ClaimResponse;
import com.idm.insuranceclaimservicev1.service.ClaimService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import reactor.core.publisher.Mono;

@Controller
@RequestMapping("/api/v1/claims")
@Slf4j
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    Mono<ResponseEntity<ClaimResponse>> createClaim(@Valid @RequestBody ClaimRequest claimRequest) {
        log.info("Creating claim {}", claimRequest);
        return claimService.createClaim(claimRequest)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @PostMapping("/{id}/evaluate")
    Mono<ResponseEntity<ClaimEvaluationResponse>> evaluateClaim(@PathVariable Long id) {
        log.info("Evaluating claim {}", id);
        return claimService.evaluateClaim(id)
                .map(ResponseEntity::ok);
    }
}
