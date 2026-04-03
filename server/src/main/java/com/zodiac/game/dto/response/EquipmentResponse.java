package com.zodiac.game.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

public class EquipmentResponse {

    @Getter
    @Builder
    @AllArgsConstructor
    public static class EquipResult {
        private Long userEquipmentId;
        private Long equippedCharacterId;
        private String slotType;
        private String message;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class EnhanceResult {
        private Long userEquipmentId;
        private int beforeLevel;
        private int afterLevel;
        private long goldSpent;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class EquipmentInfo {
        private Long userEquipmentId;
        private Long equipmentId;
        private String name;
        private String slotType;
        private String rarity;
        private int level;
        private boolean isEquipped;
        private Long equippedCharacterId;
        private int hp;
        private int attack;
        private int defense;
    }
}
