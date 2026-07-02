package com.equipment.dto;

import com.equipment.entity.Equipment;
import com.equipment.entity.EquipmentType;

public final class EquipmentMapper {

    private EquipmentMapper() {
    }

    public static EquipmentTypeResponse toResponse(EquipmentType entity) {
        return EquipmentTypeResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .manufacturer(entity.getManufacturer())
                .maintenanceIntervalDays(entity.getMaintenanceIntervalDays())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public static EquipmentResponse toResponse(Equipment entity, EquipmentType type) {
        return EquipmentResponse.builder()
                .id(entity.getId())
                .equipmentTypeId(entity.getEquipmentTypeId())
                .name(entity.getName())
                .inventoryNumber(entity.getInventoryNumber())
                .location(entity.getLocation())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .decommissionedAt(entity.getDecommissionedAt())
                .equipmentType(type != null ? toResponse(type) : null)
                .build();
    }

    public static EquipmentInternalResponse toInternalResponse(Equipment entity, EquipmentType type) {
        return EquipmentInternalResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .inventoryNumber(entity.getInventoryNumber())
                .location(entity.getLocation())
                .status(entity.getStatus())
                .equipmentType(type != null ? EquipmentTypeInternalResponse.builder()
                        .id(type.getId())
                        .name(type.getName())
                        .description(type.getDescription())
                        .manufacturer(type.getManufacturer())
                        .maintenanceIntervalDays(type.getMaintenanceIntervalDays())
                        .build() : null)
                .build();
    }
}
