package com.zodiac.game.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

public class HomeResponse {

    @Getter
    @Builder
    @AllArgsConstructor
    public static class HomeData {
        private ProfileInfo profile;
        private CurrencyInfo currency;
        private IdleRewardPreview idleReward;
        private int unreadMailCount;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class ProfileInfo {
        private Long userId;
        private String nickname;
        private int level;
        private long exp;
        private long mainTeamPower;
        private Long currentStageId;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class CurrencyInfo {
        private long gold;
        private long gem;
        private long growthStone;
        private long promotionStone;
        private long normalTicket;
        private long premiumTicket;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class IdleRewardPreview {
        private int accumulatedMinutes;
        private int maxIdleMinutes;
        private List<RewardItem> rewards;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class RewardItem {
        private String type;
        private long amount;
    }
}
