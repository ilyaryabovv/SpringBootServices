package com.equipment.dto;

import com.equipment.enums.EquipmentStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class EquipmentResponse {

    private Long id;
    private Long equipmentTypeId;
    private String name;
    private String inventoryNumber;
    private String location;
    private EquipmentStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime decommissionedAt;
    private EquipmentTypeResponse equipmentType;
}
