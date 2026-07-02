package com.maintenance.dto;

import com.maintenance.enums.EquipmentStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EquipmentStatusUpdateDto {

    private EquipmentStatus status;
}
