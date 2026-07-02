package com.maintenance.repository;

import com.maintenance.entity.ServiceRequest;
import com.maintenance.enums.ServiceRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long>, JpaSpecificationExecutor<ServiceRequest> {

    boolean existsByEquipmentIdAndStatusIn(Long equipmentId, Iterable<ServiceRequestStatus> statuses);
}
