package com.equipment.service;

import com.equipment.dto.EquipmentTypeRequest;
import com.equipment.dto.EquipmentTypeResponse;
import com.equipment.entity.EquipmentType;
import com.equipment.exception.BusinessRuleException;
import com.equipment.exception.ConflictException;
import com.equipment.exception.ResourceNotFoundException;
import com.equipment.repository.EquipmentRepository;
import com.equipment.repository.EquipmentTypeRepository;
import com.equipment.dto.EquipmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipmentTypeService {

    private final EquipmentTypeRepository equipmentTypeRepository;
    private final EquipmentRepository equipmentRepository;

    @Transactional
    public EquipmentTypeResponse create(EquipmentTypeRequest request) {
        validateMaintenanceInterval(request.getMaintenanceIntervalDays());
        if (equipmentTypeRepository.existsByName(request.getName())) {
            throw new ConflictException("Equipment type name must be unique");
        }

        EquipmentType entity = new EquipmentType();
        entity.setName(request.getName());
        entity.setDescription(request.getDescription());
        entity.setManufacturer(request.getManufacturer());
        entity.setMaintenanceIntervalDays(request.getMaintenanceIntervalDays());

        return EquipmentMapper.toResponse(equipmentTypeRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<EquipmentTypeResponse> findAll() {
        return equipmentTypeRepository.findAll().stream()
                .map(EquipmentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipmentTypeResponse findById(Long id) {
        return EquipmentMapper.toResponse(getEntity(id));
    }

    @Transactional
    public EquipmentTypeResponse update(Long id, EquipmentTypeRequest request) {
        validateMaintenanceInterval(request.getMaintenanceIntervalDays());
        EquipmentType entity = getEntity(id);

        equipmentTypeRepository.findByName(request.getName())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("Equipment type name must be unique");
                });

        entity.setName(request.getName());
        entity.setDescription(request.getDescription());
        entity.setManufacturer(request.getManufacturer());
        entity.setMaintenanceIntervalDays(request.getMaintenanceIntervalDays());

        return EquipmentMapper.toResponse(equipmentTypeRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        getEntity(id);
        if (equipmentRepository.existsByEquipmentTypeId(id)) {
            throw new ConflictException("Cannot delete equipment type with linked equipment");
        }
        equipmentTypeRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public EquipmentType getEntity(Long id) {
        return equipmentTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment type not found: " + id));
    }

    private void validateMaintenanceInterval(Integer days) {
        if (days == null || days <= 0) {
            throw new BusinessRuleException("maintenanceIntervalDays must be a positive number");
        }
    }
}
