
package com.idm.insuranceclaimservicev1.mapper;

import com.idm.insuranceclaimservicev1.dto.ClaimRequest;
import com.idm.insuranceclaimservicev1.dto.ClaimResponse;
import com.idm.insuranceclaimservicev1.entity.Claim;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class ClaimMapper {

    /**
     * Convierte un ClaimRequest a una entidad Claim
     */
    public Claim toEntity(ClaimRequest claimRequest, String status) {
        Claim claim = new Claim();
        claim.setPolicyNumber(claimRequest.policyNumber());
        claim.setDescription(claimRequest.description());
        claim.setAmountRequested(claimRequest.amountRequested());
        claim.setClaimDate(LocalDate.now());
        claim.setStatus(status);
        return claim;
    }

    /**
     * Convierte una entidad Claim a un ClaimResponse
     */
    public ClaimResponse toResponse(Claim claim) {
        return new ClaimResponse(
                claim.getId(),
                claim.getPolicyNumber(),
                claim.getClaimDate(),
                claim.getDescription(),
                claim.getAmountRequested(),
                claim.getStatus()
        );
    }
}