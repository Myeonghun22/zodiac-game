package com.zodiac.game.service;

import com.zodiac.game.common.exception.GameException;
import com.zodiac.game.common.exception.GameException.ErrorCode;
import com.zodiac.game.domain.entity.MstStage;
import com.zodiac.game.domain.entity.UserCurrency;
import com.zodiac.game.domain.entity.UserIdleReward;
import com.zodiac.game.domain.repository.MstStageRepository;
import com.zodiac.game.domain.repository.UserCurrencyRepository;
import com.zodiac.game.domain.repository.UserIdleRewardRepository;
import com.zodiac.game.dto.response.HomeResponse;
import com.zodiac.game.dto.response.HomeResponse.CurrencyInfo;
import com.zodiac.game.dto.response.HomeResponse.RewardItem;
import com.zodiac.game.dto.response.IdleRewardResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class IdleRewardService {

    private final UserIdleRewardRepository userIdleRewardRepository;
    private final UserCurrencyRepository userCurrencyRepository;
    private final MstStageRepository mstStageRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CLAIM_LOCK_KEY = "idle:claim:lock:";
    private static final int CLAIM_LOCK_SECONDS = 5;

    /**
     * 방치 보상 수령
     * Redis lock으로 중복 요청 방지
     */
    @Transactional
    public IdleRewardResponse.ClaimResult claimReward(Long userId) {
        // 중복 요청 방지 (Redis SETNX)
        String lockKey = CLAIM_LOCK_KEY + userId;
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, "1", CLAIM_LOCK_SECONDS, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(acquired)) {
            throw new GameException(ErrorCode.DUPLICATE_REQUEST);
        }

        try {
            UserIdleReward idleReward = userIdleRewardRepository.findById(userId)
                    .orElseThrow(() -> new GameException(ErrorCode.ACCOUNT_NOT_FOUND));

            int accMinutes = idleReward.calculateAccumulatedMinutes();
            if (accMinutes <= 0) {
                return IdleRewardResponse.ClaimResult.builder()
                        .claimedMinutes(0)
                        .rewards(List.of())
                        .updatedCurrency(getCurrentCurrency(userId))
                        .build();
            }

            // 보상 계산
            List<RewardItem> rewards = new ArrayList<>();
            if (idleReward.getBaseStageId() != null) {
                MstStage stage = mstStageRepository.findById(idleReward.getBaseStageId())
                        .orElse(null);
                if (stage != null) {
                    long gold = (long) stage.getIdleGoldPerMin() * accMinutes;
                    long growthStone = (long) stage.getIdleExpPerMin() * accMinutes;

                    // 재화 지급
                    UserCurrency currency = userCurrencyRepository.findById(userId)
                            .orElseThrow(() -> new GameException(ErrorCode.ACCOUNT_NOT_FOUND));
                    if (gold > 0) {
                        currency.addGold(gold);
                        rewards.add(new RewardItem("GOLD", gold));
                    }
                    if (growthStone > 0) {
                        currency.addGrowthStone(growthStone);
                        rewards.add(new RewardItem("GROWTH_STONE", growthStone));
                    }
                }
            }

            // 방치 보상 상태 리셋
            idleReward.claim();

            log.info("방치 보상 수령: userId={}, minutes={}, rewards={}", userId, accMinutes, rewards.size());

            return IdleRewardResponse.ClaimResult.builder()
                    .claimedMinutes(accMinutes)
                    .rewards(rewards)
                    .updatedCurrency(getCurrentCurrency(userId))
                    .build();

        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    private CurrencyInfo getCurrentCurrency(Long userId) {
        UserCurrency currency = userCurrencyRepository.findById(userId)
                .orElseThrow(() -> new GameException(ErrorCode.ACCOUNT_NOT_FOUND));
        return HomeService.buildCurrencyInfo(currency);
    }
}
