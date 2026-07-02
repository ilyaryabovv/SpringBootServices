package com.equipment.dto;

import com.equipment.enums.EquipmentStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EquipmentInternalResponse {

    private Long id;
    private String name;
    private String inventoryNumber;
    private String location;
    private EquipmentStatus status;
    private EquipmentTypeInternalResponse equipmentType;
}
