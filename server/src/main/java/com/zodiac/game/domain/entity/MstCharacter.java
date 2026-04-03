package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "mst_character")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class MstCharacter extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "character_id")
    private Long characterId;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "zodiac_type", nullable = false, length = 20)
    private String zodiacType;

    @Column(name = "rarity", nullable = false, length = 20)
    private String rarity;

    @Column(name = "role_type", nullable = false, length = 20)
    private String roleType;

    @Column(name = "element_type", nullable = false, length = 20)
    private String elementType;

    @Column(name = "position_type", nullable = false, length = 20)
    private String positionType;

    @Column(name = "base_hp", nullable = false)
    private Integer baseHp;

    @Column(name = "base_attack", nullable = false)
    private Integer baseAttack;

    @Column(name = "base_defense", nullable = false)
    private Integer baseDefense;

    @Column(name = "base_speed", nullable = false)
    private Integer baseSpeed;

    @Column(name = "crit_rate", nullable = false)
    private BigDecimal critRate;

    @Column(name = "crit_damage", nullable = false)
    private BigDecimal critDamage;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @OneToMany(mappedBy = "character", fetch = FetchType.LAZY)
    @Builder.Default
    private List<MstCharacterSkill> skills = new ArrayList<>();
}
