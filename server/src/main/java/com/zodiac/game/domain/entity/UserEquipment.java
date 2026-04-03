package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_equipment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class UserEquipment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_equipment_id")
    private Long userEquipmentId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "equipment_id", nullable = false)
    private Long equipmentId;

    @Column(name = "level", nullable = false)
    @Builder.Default
    private Integer level = 0;

    @Column(name = "is_equipped", nullable = false)
    @Builder.Default
    private Boolean isEquipped = false;

    @Column(name = "equipped_user_character_id")
    private Long equippedUserCharacterId;

    @Column(name = "slot_type", nullable = false, length = 20)
    private String slotType;

    @Column(name = "acquired_at", nullable = false)
    @Builder.Default
    private LocalDateTime acquiredAt = LocalDateTime.now();

    // ── 비즈니스 메서드 ──

    public void equipTo(Long userCharacterId) {
        this.isEquipped = true;
        this.equippedUserCharacterId = userCharacterId;
    }

    public void unequip() {
        this.isEquipped = false;
        this.equippedUserCharacterId = null;
    }

    public void enhance(int levels) {
        this.level += levels;
    }
}
