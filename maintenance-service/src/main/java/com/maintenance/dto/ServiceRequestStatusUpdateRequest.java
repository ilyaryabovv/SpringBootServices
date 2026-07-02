package com.maintenance.dto;

import com.maintenance.enums.ServiceRequestStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ServiceRequestStatusUpdateRequest {

    @NotNull
    private ServiceRequestStatus status;
}
