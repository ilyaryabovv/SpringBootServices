package com.maintenance.dto;

import com.maintenance.enums.Priority;
import com.maintenance.enums.ServiceRequestStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ServiceRequestResponse {

    private Long id;
    private Long equipmentId;
    private String equipmentName;
    private String equipmentInventoryNumber;
    private Long equipmentTypeId;
    private String equipmentTypeName;
    private String manufacturer;
    private Integer maintenanceIntervalDays;
    private String title;
    private String description;
    private ServiceRequestStatus status;
    private Priority priority;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;
}
