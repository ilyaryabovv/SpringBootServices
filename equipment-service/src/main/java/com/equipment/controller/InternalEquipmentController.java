package com.equipment.controller;

import com.equipment.dto.EquipmentInternalResponse;
import com.equipment.dto.EquipmentStatusUpdateRequest;
import com.equipment.service.EquipmentService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/equipment")
@RequiredArgsConstructor
@Hidden
public class InternalEquipmentController {

    private final EquipmentService equipmentService;

    @Operation(summary = "Получить оборудование (internal)")
    @GetMapping("/{id}")
    public EquipmentInternalResponse findById(@PathVariable Long id) {
        return equipmentService.findInternalById(id);
    }

    @Operation(summary = "Изменить статус оборудования (internal)")
    @PatchMapping("/{id}/status")
    public EquipmentInternalResponse updateStatus(@PathVariable Long id,
                                                  @Valid @RequestBody EquipmentStatusUpdateRequest request) {
        return equipmentService.updateStatus(id, request.getStatus());
    }
}
