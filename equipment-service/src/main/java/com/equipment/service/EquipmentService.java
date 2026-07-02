package com.equipment.service;

import com.equipment.client.MaintenanceRestClient;
import com.equipment.dto.*;
import com.equipment.entity.Equipment;
import com.equipment.entity.EquipmentType;
import com.equipment.enums.EquipmentStatus;
import com.equipment.exception.BusinessRuleException;
import com.equipment.exception.ConflictException;
import com.equipment.exception.ResourceNotFoundException;
import com.equipment.repository.EquipmentRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentTypeService equipmentTypeService;
    private final MaintenanceRestClient maintenanceRestClient;

    @Transactional
    public EquipmentResponse create(EquipmentRequest request) {
        EquipmentType type = equipmentTypeService.getEntity(request.getEquipmentTypeId());

        if (equipmentRepository.existsByInventoryNumber(request.getInventoryNumber())) {
            throw new ConflictException("Inventory number must be unique");
        }

        Equipment entity = new Equipment();
        entity.setEquipmentTypeId(type.getId());
        entity.setName(request.getName());
        entity.setInventoryNumber(request.getInventoryNumber());
        entity.setLocation(request.getLocation());
        entity.setStatus(request.getStatus() != null ? request.getStatus() : EquipmentStatus.AVAILABLE);

        if (entity.getStatus() == EquipmentStatus.DECOMMISSIONED) {
            entity.setDecommissionedAt(LocalDateTime.now());
        }

        return EquipmentMapper.toResponse(equipmentRepository.save(entity), type);
    }

    @Transactional(readOnly = true)
    public List<EquipmentResponse> findAll(Long typeId) {
        Specification<Equipment> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (typeId != null) {
                predicates.add(cb.equal(root.get("equipmentTypeId"), typeId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return equipmentRepository.findAll(spec).stream()
                .map(this::toResponseWithType)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipmentResponse findById(Long id) {
        return toResponseWithType(getEntity(id));
    }

    @Transactional(readOnly = true)
    public EquipmentInternalResponse findInternalById(Long id) {
        Equipment entity = getEntity(id);
        EquipmentType type = equipmentTypeService.getEntity(entity.getEquipmentTypeId());
        return EquipmentMapper.toInternalResponse(entity, type);
    }

    @Transactional
    public EquipmentResponse update(Long id, EquipmentRequest request) {
        Equipment entity = getEntity(id);
        EquipmentType type = equipmentTypeService.getEntity(request.getEquipmentTypeId());

        equipmentRepository.findByInventoryNumber(request.getInventoryNumber())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("Inventory number must be unique");
                });

        EquipmentStatus newStatus = request.getStatus() != null ? request.getStatus() : entity.getStatus();
        validateStatusTransition(entity.getStatus(), newStatus);

        entity.setEquipmentTypeId(type.getId());
        entity.setName(request.getName());
        entity.setInventoryNumber(request.getInventoryNumber());
        entity.setLocation(request.getLocation());
        applyStatus(entity, newStatus);

        return EquipmentMapper.toResponse(equipmentRepository.save(entity), type);
    }

    @Transactional
    public void delete(Long id) {
        getEntity(id);
        if (maintenanceRestClient.hasActiveRequests(id)) {
            throw new ConflictException("Cannot delete equipment with active service requests");
        }
        equipmentRepository.deleteById(id);
    }

    @Transactional
    public EquipmentInternalResponse updateStatus(Long id, EquipmentStatus status) {
        Equipment entity = getEntity(id);
        validateStatusTransition(entity.getStatus(), status);
        applyStatus(entity, status);
        Equipment saved = equipmentRepository.save(entity);
        EquipmentType type = equipmentTypeService.getEntity(saved.getEquipmentTypeId());
        return EquipmentMapper.toInternalResponse(saved, type);
    }

    @Transactional(readOnly = true)
    public Equipment getEntity(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found: " + id));
    }

    private EquipmentResponse toResponseWithType(Equipment entity) {
        EquipmentType type = equipmentTypeService.getEntity(entity.getEquipmentTypeId());
        return EquipmentMapper.toResponse(entity, type);
    }

    private void validateStatusTransition(EquipmentStatus current, EquipmentStatus target) {
        if (current == EquipmentStatus.UNDER_MAINTENANCE && target == EquipmentStatus.DECOMMISSIONED) {
            throw new BusinessRuleException("Equipment under maintenance cannot be decommissioned");
        }
    }

    private void applyStatus(Equipment entity, EquipmentStatus status) {
        EquipmentStatus previous = entity.getStatus();
        entity.setStatus(status);
        if (status == EquipmentStatus.DECOMMISSIONED && previous != EquipmentStatus.DECOMMISSIONED) {
            entity.setDecommissionedAt(LocalDateTime.now());
        }
        if (status != EquipmentStatus.DECOMMISSIONED) {
            entity.setDecommissionedAt(null);
        }
    }
}
