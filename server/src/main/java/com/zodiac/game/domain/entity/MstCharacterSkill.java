package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "mst_character_skill")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class MstCharacterSkill extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "skill_id")
    private Long skillId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    private MstCharacter character;

    @Column(name = "skill_type", nullable = false, length = 20)
    private String skillType;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "unlock_level", nullable = false)
    private Integer unlockLevel;

    @Column(name = "base_multiplier", nullable = false)
    private BigDecimal baseMultiplier;

    @Column(name = "cooldown_sec", nullable = false)
    private BigDecimal cooldownSec;

    @Column(name = "target_type", nullable = false, length = 30)
    private String targetType;

    @Column(name = "effect_type", nullable = false, length = 30)
    private String effectType;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
