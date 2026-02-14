package com.idm.insuranceclaimservicev1.repository;

import com.idm.insuranceclaimservicev1.entity.Claim;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface ClaimRepository extends ReactiveCrudRepository<Claim, Long> {
}
