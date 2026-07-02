package com.equipment.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class MaintenanceRestClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public MaintenanceRestClient(RestTemplate restTemplate,
                               @Value("${clients.maintenance-service.url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public boolean hasActiveRequests(Long equipmentId) {
        Boolean result = restTemplate.getForObject(
                baseUrl + "/internal/service-requests/active?equipmentId={equipmentId}",
                Boolean.class,
                equipmentId);
        return Boolean.TRUE.equals(result);
    }
}
