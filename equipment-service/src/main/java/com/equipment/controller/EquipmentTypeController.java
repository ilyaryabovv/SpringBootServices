package com.equipment.controller;

import com.equipment.dto.EquipmentTypeRequest;
import com.equipment.dto.EquipmentTypeResponse;
import com.equipment.service.EquipmentTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment-types")
@RequiredArgsConstructor
@Tag(name = "Equipment Types")
public class EquipmentTypeController {

    private final EquipmentTypeService equipmentTypeService;

    @Operation(summary = "Создать тип оборудования")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipmentTypeResponse create(@Valid @RequestBody EquipmentTypeRequest request) {
        return equipmentTypeService.create(request);
    }

    @Operation(summary = "Получить список типов оборудования")
    @GetMapping
    public List<EquipmentTypeResponse> findAll() {
        return equipmentTypeService.findAll();
    }

    @Operation(summary = "Получить тип оборудования по ID")
    @GetMapping("/{id}")
    public EquipmentTypeResponse findById(@PathVariable Long id) {
        return equipmentTypeService.findById(id);
    }

    @Operation(summary = "Обновить тип оборудования")
    @PutMapping("/{id}")
    public EquipmentTypeResponse update(@PathVariable Long id, @Valid @RequestBody EquipmentTypeRequest request) {
        return equipmentTypeService.update(id, request);
    }

    @Operation(summary = "Удалить тип оборудования")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        equipmentTypeService.delete(id);
    }
}
