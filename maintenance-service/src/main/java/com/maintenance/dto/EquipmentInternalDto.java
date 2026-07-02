package com.maintenance.dto;

import com.maintenance.enums.EquipmentStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EquipmentInternalDto {

    private Long id;
    private String name;
    private String inventoryNumber;
    private String location;
    private EquipmentStatus status;
    private EquipmentTypeInternalDto equipmentType;
}
