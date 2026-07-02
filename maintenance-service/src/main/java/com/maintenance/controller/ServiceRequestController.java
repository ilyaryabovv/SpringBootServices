package com.maintenance.controller;

import com.maintenance.dto.*;
import com.maintenance.enums.Priority;
import com.maintenance.enums.ServiceRequestStatus;
import com.maintenance.service.ServiceRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-requests")
@RequiredArgsConstructor
@Tag(name = "Service Requests")
public class ServiceRequestController {

    private final ServiceRequestService serviceRequestService;

    @Operation(summary = "Создать заявку на обслуживание")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceRequestResponse create(@Valid @RequestBody ServiceRequestCreateRequest request) {
        return serviceRequestService.create(request);
    }

    @Operation(summary = "Получить список заявок (фильтры: status, priority, equipmentId)")
    @GetMapping
    public List<ServiceRequestResponse> findAll(
            @RequestParam(required = false) ServiceRequestStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Long equipmentId) {
        return serviceRequestService.findAll(status, priority, equipmentId);
    }

    @Operation(summary = "Получить заявку по ID")
    @GetMapping("/{id}")
    public ServiceRequestResponse findById(@PathVariable Long id) {
        return serviceRequestService.findById(id);
    }

    @Operation(summary = "Обновить заявку")
    @PutMapping("/{id}")
    public ServiceRequestResponse update(@PathVariable Long id,
                                         @Valid @RequestBody ServiceRequestUpdateRequest request) {
        return serviceRequestService.update(id, request);
    }

    @Operation(summary = "Изменить статус заявки")
    @PatchMapping("/{id}/status")
    public ServiceRequestResponse updateStatus(@PathVariable Long id,
                                               @Valid @RequestBody ServiceRequestStatusUpdateRequest request) {
        return serviceRequestService.updateStatus(id, request.getStatus());
    }

    @Operation(summary = "Удалить заявку")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        serviceRequestService.delete(id);
    }
}
