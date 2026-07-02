package com.maintenance.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EquipmentTypeInternalDto {

    private Long id;
    private String name;
    private String description;
    private String manufacturer;
    private Integer maintenanceIntervalDays;
}
