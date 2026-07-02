package com.maintenance.controller;

import com.maintenance.service.ServiceRequestService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/service-requests")
@RequiredArgsConstructor
@Hidden
public class InternalServiceRequestController {

    private final ServiceRequestService serviceRequestService;

    @Operation(summary = "Проверить наличие активных заявок (internal)")
    @GetMapping("/active")
    public boolean hasActiveRequests(@RequestParam Long equipmentId) {
        return serviceRequestService.hasActiveRequests(equipmentId);
    }
}
