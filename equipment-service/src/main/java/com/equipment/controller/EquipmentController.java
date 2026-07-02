package com.equipment.controller;

import com.equipment.dto.EquipmentRequest;
import com.equipment.dto.EquipmentResponse;
import com.equipment.service.EquipmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
@Tag(name = "Equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;

    @Operation(summary = "Создать оборудование")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipmentResponse create(@Valid @RequestBody EquipmentRequest request) {
        return equipmentService.create(request);
    }

    @Operation(summary = "Получить список оборудования (фильтр: typeId)")
    @GetMapping
    public List<EquipmentResponse> findAll(@RequestParam(required = false) Long typeId) {
        return equipmentService.findAll(typeId);
    }

    @Operation(summary = "Получить оборудование по ID")
    @GetMapping("/{id}")
    public EquipmentResponse findById(@PathVariable Long id) {
        return equipmentService.findById(id);
    }

    @Operation(summary = "Обновить оборудование")
    @PutMapping("/{id}")
    public EquipmentResponse update(@PathVariable Long id, @Valid @RequestBody EquipmentRequest request) {
        return equipmentService.update(id, request);
    }

    @Operation(summary = "Удалить оборудование")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        equipmentService.delete(id);
    }
}
