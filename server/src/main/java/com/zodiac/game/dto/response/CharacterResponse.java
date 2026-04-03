package com.zodiac.game.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

public class CharacterResponse {

    @Getter
    @Builder
    @AllArgsConstructor
    public static class CharacterInfo {
        private Long userCharacterId;
        private Long characterId;
        private String code;
        private String name;
        private String zodiacType;
        private String rarity;
        private String roleType;
        private String elementType;
        private String positionType;
        private int level;
        private long exp;
        private int promotion;
        private int transcendence;
        private int awakening;
        private CharacterStats stats;
        private List<SkillInfo> skills;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class CharacterStats {
        private int hp;
        private int attack;
        private int defense;
        private int speed;
        private BigDecimal critRate;
        private BigDecimal critDamage;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class SkillInfo {
        private Long skillId;
        private String skillType;
        private String name;
        private String description;
        private int unlockLevel;
        private BigDecimal baseMultiplier;
        private BigDecimal cooldownSec;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class LevelUpResult {
        private Long userCharacterId;
        private int beforeLevel;
        private int afterLevel;
        private long goldSpent;
        private long growthStoneSpent;
    }
}
