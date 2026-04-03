package com.zodiac.game.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

public class GachaResponse {

    @Getter
    @Builder
    @AllArgsConstructor
    public static class PullResult {
        private List<GachaResultItem> results;
        private int pityCount;
        private long gemsSpent;
        private long remainingGems;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class GachaResultItem {
        private String rewardType;       // CHARACTER, ITEM
        private Long rewardTargetId;
        private String rarity;           // R, SR, SSR
        private String name;
        private boolean isNew;           // 신규 획득 여부
        private int pityCount;
    }
}
