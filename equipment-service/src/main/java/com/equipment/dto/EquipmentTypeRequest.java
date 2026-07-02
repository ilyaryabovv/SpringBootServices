package com.equipment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EquipmentTypeRequest {

    @NotBlank
    private String name;

    private String description;

    @NotBlank
    private String manufacturer;

    @Positive
    private Integer maintenanceIntervalDays;
}
