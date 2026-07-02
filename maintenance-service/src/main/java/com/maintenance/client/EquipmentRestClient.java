package com.maintenance.client;

import com.maintenance.dto.EquipmentInternalDto;
import com.maintenance.dto.EquipmentStatusUpdateDto;
import com.maintenance.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class EquipmentRestClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public EquipmentRestClient(RestTemplate restTemplate,
                               @Value("${clients.equipment-service.url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public EquipmentInternalDto getEquipment(Long id) {
        try {
            return restTemplate.getForObject(
                    baseUrl + "/internal/equipment/{id}",
                    EquipmentInternalDto.class,
                    id);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Equipment not found: " + id);
        }
    }

    public void updateEquipmentStatus(Long id, EquipmentStatusUpdateDto request) {
        restTemplate.exchange(
                baseUrl + "/internal/equipment/{id}/status",
                HttpMethod.PATCH,
                new HttpEntity<>(request),
                Void.class,
                id);
    }
}
