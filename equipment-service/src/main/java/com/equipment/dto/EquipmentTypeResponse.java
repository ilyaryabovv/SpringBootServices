package com.equipment.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class EquipmentTypeResponse {

    private Long id;
    private String name;
    private String description;
    private String manufacturer;
    private Integer maintenanceIntervalDays;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
