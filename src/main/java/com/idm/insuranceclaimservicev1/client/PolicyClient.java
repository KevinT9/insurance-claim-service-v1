package com.idm.insuranceclaimservicev1.client;

import com.idm.insuranceclaimservicev1.config.ExternalServicesProperties;
import com.idm.insuranceclaimservicev1.dto.PolicyResponse;
import com.idm.insuranceclaimservicev1.exception.PolicyNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class PolicyClient {

    private final WebClient webClient;

    public PolicyClient(WebClient.Builder builder, ExternalServicesProperties properties) {
        this.webClient = builder
                .baseUrl(properties.getPolicy().getBaseUrl())
                .build();
    }

    public Mono<PolicyResponse> getPolicy(String policyNumber) {
        log.info("Getting policy {}", policyNumber);
        return webClient.get()
                .uri("/api/v1/policies/{number}", policyNumber)
                .retrieve()
                .onStatus(HttpStatusCode::is5xxServerError, ClientResponse::createException)
                .bodyToMono(PolicyResponse.class)
                .onErrorMap(WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode().value() == 404) {
                        return new PolicyNotFoundException(policyNumber);
                    }
                    return ex;
                });
    }
}
