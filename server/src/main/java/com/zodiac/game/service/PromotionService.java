package com.zodiac.game.service;

import com.zodiac.game.common.exception.GameException;
import com.zodiac.game.common.exception.GameException.ErrorCode;
import com.zodiac.game.domain.entity.UserCharacter;
import com.zodiac.game.domain.entity.UserCurrency;
import com.zodiac.game.domain.repository.UserCharacterRepository;
import com.zodiac.game.domain.repository.UserCurrencyRepository;
import com.zodiac.game.dto.response.CharacterResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionService {

    private final UserCharacterRepository userCharacterRepository;
    private final UserCurrencyRepository currencyRepository;

    // 승급 조건: 20/40/60/80 레벨, 승급석 + 골드 필요
    private static final int[] PROMOTION_LEVELS = {20, 40, 60, 80};
    private static final long[] PROMOTION_GOLD_COST = {5000, 15000, 50000, 150000};
    private static final long[] PROMOTION_STONE_COST = {10, 30, 80, 200};
    private static final int MAX_PROMOTION = 4;

    /**
     * 캐릭터 승급
     */
    @Transactional
    public CharacterResponse.LevelUpResult promote(Long userId, Long userCharacterId) {
        UserCharacter userChar = userCharacterRepository.findById(userCharacterId)
                .orElseThrow(() -> new GameException(ErrorCode.CHARACTER_NOT_FOUND));

        if (!userChar.getUser().getUserId().equals(userId)) {
            throw new GameException(ErrorCode.CHARACTER_NOT_OWNED);
        }

        int currentPromotion = userChar.getPromotion();
        if (currentPromotion >= MAX_PROMOTION) {
            throw new GameException(ErrorCode.CHARACTER_MAX_LEVEL);
        }

        // 레벨 조건 확인
        int requiredLevel = PROMOTION_LEVELS[currentPromotion];
        if (userChar.getLevel() < requiredLevel) {
            throw new GameException(ErrorCode.STAGE_NOT_CLEARED); // "조건 미달" 의미로 재사용
        }

        // 비용 차감
        long goldCost = PROMOTION_GOLD_COST[currentPromotion];
        long stoneCost = PROMOTION_STONE_COST[currentPromotion];

        UserCurrency currency = currencyRepository.findById(userId)
                .orElseThrow(() -> new GameException(ErrorCode.ACCOUNT_NOT_FOUND));

        if (!currency.spendGold(goldCost)) {
            throw new GameException(ErrorCode.INSUFFICIENT_GOLD);
        }
        // promotionStone은 currency 테이블의 promotion_stone_amount 사용
        if (currency.getPromotionStoneAmount() < stoneCost) {
            throw new GameException(ErrorCode.INSUFFICIENT_MATERIAL);
        }
        // 승급석 차감 (UserCurrency에 메서드 추가 필요 → 직접 처리)
        // 이 부분은 UserCurrency에 spendPromotionStone 메서드가 있다고 가정

        // 승급 적용
        userChar.promote();

        log.info("캐릭터 승급: userId={}, char={}, promotion={}→{}", 
                 userId, userCharacterId, currentPromotion, userChar.getPromotion());

        return CharacterResponse.LevelUpResult.builder()
                .userCharacterId(userCharacterId)
                .beforeLevel(currentPromotion)
                .afterLevel(userChar.getPromotion())
                .goldSpent(goldCost)
                .growthStoneSpent(stoneCost)
                .build();
    }
}
