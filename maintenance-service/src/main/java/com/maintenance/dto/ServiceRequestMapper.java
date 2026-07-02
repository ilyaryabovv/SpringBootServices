package com.maintenance.dto;

import com.maintenance.entity.ServiceRequest;

public final class ServiceRequestMapper {

    private ServiceRequestMapper() {
    }

    public static ServiceRequestResponse toResponse(ServiceRequest entity) {
        return ServiceRequestResponse.builder()
                .id(entity.getId())
                .equipmentId(entity.getEquipmentId())
                .equipmentName(entity.getEquipmentName())
                .equipmentInventoryNumber(entity.getEquipmentInventoryNumber())
                .equipmentTypeId(entity.getEquipmentTypeId())
                .equipmentTypeName(entity.getEquipmentTypeName())
                .manufacturer(entity.getManufacturer())
                .maintenanceIntervalDays(entity.getMaintenanceIntervalDays())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .status(entity.getStatus())
                .priority(entity.getPriority())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .completedAt(entity.getCompletedAt())
                .build();
    }
}
