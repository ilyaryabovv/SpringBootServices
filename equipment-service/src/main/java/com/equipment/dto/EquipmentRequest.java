package com.equipment.dto;

import com.equipment.enums.EquipmentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EquipmentRequest {

    @NotNull
    private Long equipmentTypeId;

    @NotBlank
    private String name;

    @NotBlank
    private String inventoryNumber;

    @NotBlank
    private String location;

    private EquipmentStatus status;
}
