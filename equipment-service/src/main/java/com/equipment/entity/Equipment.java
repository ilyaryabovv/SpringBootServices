package com.equipment.entity;

import com.equipment.enums.EquipmentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;

@Entity
@Table(name = "equipment")
@Getter
@Setter
@SQLDelete(sql = "UPDATE equipment SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "equipment_type_id", nullable = false)
    private Long equipmentTypeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_type_id", insertable = false, updatable = false)
    private EquipmentType equipmentType;

    @Column(nullable = false)
    private String name;

    @Column(name = "inventory_number", nullable = false)
    private String inventoryNumber;

    @Column(nullable = false)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EquipmentStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "decommissioned_at")
    private LocalDateTime decommissionedAt;

    @Column(nullable = false)
    private boolean deleted = false;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = EquipmentStatus.AVAILABLE;
        }
    }
}
