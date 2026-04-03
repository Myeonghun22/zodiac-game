package com.zodiac.game.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

public class IdleRewardResponse {

    @Getter
    @Builder
    @AllArgsConstructor
    public static class ClaimResult {
        private int claimedMinutes;
        private List<HomeResponse.RewardItem> rewards;
        private HomeResponse.CurrencyInfo updatedCurrency;
    }
}
