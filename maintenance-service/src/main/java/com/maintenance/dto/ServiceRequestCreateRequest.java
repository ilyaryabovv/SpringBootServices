package com.maintenance.dto;

import com.maintenance.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ServiceRequestCreateRequest {

    @NotNull
    private Long equipmentId;

    @NotBlank
    private String title;

    @NotBlank
    private String description;

    @NotNull
    private Priority priority;
}
