package com.equipment.dto;

import com.equipment.enums.EquipmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EquipmentStatusUpdateRequest {

    @NotNull
    private EquipmentStatus status;
}
