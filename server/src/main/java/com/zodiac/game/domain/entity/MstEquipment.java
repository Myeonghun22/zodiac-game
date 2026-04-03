package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "mst_equipment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class MstEquipment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "equipment_id")
    private Long equipmentId;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "slot_type", nullable = false, length = 20)
    private String slotType;

    @Column(name = "rarity", nullable = false, length = 20)
    private String rarity;

    @Column(name = "tier", nullable = false)
    @Builder.Default
    private Integer tier = 1;

    @Column(name = "base_hp", nullable = false)
    @Builder.Default
    private Integer baseHp = 0;

    @Column(name = "base_attack", nullable = false)
    @Builder.Default
    private Integer baseAttack = 0;

    @Column(name = "base_defense", nullable = false)
    @Builder.Default
    private Integer baseDefense = 0;

    @Column(name = "set_id")
    private Long setId;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
