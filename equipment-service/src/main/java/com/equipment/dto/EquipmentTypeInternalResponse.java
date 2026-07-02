package com.equipment.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EquipmentTypeInternalResponse {

    private Long id;
    private String name;
    private String description;
    private String manufacturer;
    private Integer maintenanceIntervalDays;
}
