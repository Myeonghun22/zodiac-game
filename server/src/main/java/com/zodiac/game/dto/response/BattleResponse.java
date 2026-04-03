package com.zodiac.game.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

public class BattleResponse {

    @Getter
    @Builder
    @AllArgsConstructor
    public static class BattleResult {
        private Long stageId;
        private String stageName;
        private boolean victory;
        private int totalTurns;
        private long teamPower;
        private long recommendedPower;
        private double synergyBonus;
        private List<BattleTurnLog> turnLogs;
        private List<BattleRewardItem> rewards;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class BattleTurnLog {
        private int turn;
        private String actorName;
        private String action;
        private long damage;
        private boolean isCritical;
    }

    @Getter
    @AllArgsConstructor
    public static class BattleRewardItem {
        private String type;
        private long amount;
    }
}
