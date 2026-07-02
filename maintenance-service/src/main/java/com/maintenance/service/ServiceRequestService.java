package com.maintenance.service;

import com.maintenance.client.EquipmentRestClient;
import com.maintenance.enums.EquipmentStatus;
import com.maintenance.dto.*;
import com.maintenance.entity.ServiceRequest;
import com.maintenance.enums.Priority;
import com.maintenance.enums.ServiceRequestStatus;
import com.maintenance.exception.BusinessRuleException;
import com.maintenance.exception.ResourceNotFoundException;
import com.maintenance.repository.ServiceRequestRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ServiceRequestService {

    private static final Set<ServiceRequestStatus> ACTIVE_STATUSES = Set.of(
            ServiceRequestStatus.NEW,
            ServiceRequestStatus.IN_PROGRESS
    );

    private final ServiceRequestRepository serviceRequestRepository;
    private final EquipmentRestClient equipmentRestClient;

    @Transactional
    public ServiceRequestResponse create(ServiceRequestCreateRequest request) {
        EquipmentInternalDto equipment = equipmentRestClient.getEquipment(request.getEquipmentId());

        if (equipment.getStatus() == EquipmentStatus.DECOMMISSIONED) {
            throw new BusinessRuleException("Cannot create service request for decommissioned equipment");
        }

        ServiceRequest entity = new ServiceRequest();
        entity.setEquipmentId(equipment.getId());
        entity.setEquipmentName(equipment.getName());
        entity.setEquipmentInventoryNumber(equipment.getInventoryNumber());
        entity.setEquipmentTypeId(equipment.getEquipmentType().getId());
        entity.setEquipmentTypeName(equipment.getEquipmentType().getName());
        entity.setManufacturer(equipment.getEquipmentType().getManufacturer());
        entity.setMaintenanceIntervalDays(equipment.getEquipmentType().getMaintenanceIntervalDays());
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setPriority(request.getPriority());
        entity.setStatus(ServiceRequestStatus.NEW);

        return ServiceRequestMapper.toResponse(serviceRequestRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<ServiceRequestResponse> findAll(ServiceRequestStatus status, Priority priority, Long equipmentId) {
        Specification<ServiceRequest> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (priority != null) {
                predicates.add(cb.equal(root.get("priority"), priority));
            }
            if (equipmentId != null) {
                predicates.add(cb.equal(root.get("equipmentId"), equipmentId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return serviceRequestRepository.findAll(spec).stream()
                .map(ServiceRequestMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ServiceRequestResponse findById(Long id) {
        return ServiceRequestMapper.toResponse(getEntity(id));
    }

    @Transactional
    public ServiceRequestResponse update(Long id, ServiceRequestUpdateRequest request) {
        ServiceRequest entity = getEntity(id);
        if (entity.getStatus() == ServiceRequestStatus.DONE) {
            throw new BusinessRuleException("Completed service request cannot be edited");
        }

        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setPriority(request.getPriority());

        return ServiceRequestMapper.toResponse(serviceRequestRepository.save(entity));
    }

    @Transactional
    public ServiceRequestResponse updateStatus(Long id, ServiceRequestStatus newStatus) {
        ServiceRequest entity = getEntity(id);
        if (entity.getStatus() == ServiceRequestStatus.DONE) {
            throw new BusinessRuleException("Completed service request cannot be edited");
        }

        ServiceRequestStatus currentStatus = entity.getStatus();

        validateStatusTransition(currentStatus, newStatus);

        entity.setStatus(newStatus);
        if (newStatus == ServiceRequestStatus.DONE) {
            entity.setCompletedAt(LocalDateTime.now());
        }

        ServiceRequest saved = serviceRequestRepository.save(entity);
        syncEquipmentStatus(saved, currentStatus, newStatus);

        return ServiceRequestMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        ServiceRequest entity = getEntity(id);
        if (entity.getStatus() == ServiceRequestStatus.IN_PROGRESS) {
            throw new BusinessRuleException("Cannot delete service request in IN_PROGRESS status");
        }
        serviceRequestRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public boolean hasActiveRequests(Long equipmentId) {
        return serviceRequestRepository.existsByEquipmentIdAndStatusIn(equipmentId, ACTIVE_STATUSES);
    }

    private void validateStatusTransition(ServiceRequestStatus current, ServiceRequestStatus target) {
        if (current == target) {
            return;
        }
        if (current == ServiceRequestStatus.DONE && target == ServiceRequestStatus.IN_PROGRESS) {
            throw new BusinessRuleException("Cannot move service request from DONE to IN_PROGRESS");
        }
        if (current == ServiceRequestStatus.CANCELLED && target == ServiceRequestStatus.IN_PROGRESS) {
            throw new BusinessRuleException("Cannot move service request from CANCELLED to IN_PROGRESS");
        }
    }

    private void syncEquipmentStatus(ServiceRequest request, ServiceRequestStatus previous, ServiceRequestStatus current) {
        if (previous == ServiceRequestStatus.NEW && current == ServiceRequestStatus.IN_PROGRESS) {
            EquipmentStatusUpdateDto update = new EquipmentStatusUpdateDto();
            update.setStatus(EquipmentStatus.UNDER_MAINTENANCE);
            equipmentRestClient.updateEquipmentStatus(request.getEquipmentId(), update);
            return;
        }

        if ((current == ServiceRequestStatus.DONE || current == ServiceRequestStatus.CANCELLED)
                && ACTIVE_STATUSES.contains(previous)) {
            if (!hasActiveRequests(request.getEquipmentId())) {
                EquipmentStatusUpdateDto update = new EquipmentStatusUpdateDto();
                update.setStatus(EquipmentStatus.AVAILABLE);
                equipmentRestClient.updateEquipmentStatus(request.getEquipmentId(), update);
            }
        }
    }

    private ServiceRequest getEntity(Long id) {
        return serviceRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found: " + id));
    }
}
