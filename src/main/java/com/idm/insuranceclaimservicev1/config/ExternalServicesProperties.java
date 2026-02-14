package com.idm.insuranceclaimservicev1.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "external.services")
public class ExternalServicesProperties {
    private Policy policy = new Policy();

    @Data
    public static class Policy {
        private String baseUrl = "http://localhost:8080";
    }
}