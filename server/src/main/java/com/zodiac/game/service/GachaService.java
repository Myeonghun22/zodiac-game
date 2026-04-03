package com.zodiac.game.service;

import com.zodiac.game.common.exception.GameException;
import com.zodiac.game.common.exception.GameException.ErrorCode;
import com.zodiac.game.domain.entity.*;
import com.zodiac.game.domain.repository.*;
import com.zodiac.game.dto.response.GachaResponse;
import com.zodiac.game.dto.response.GachaResponse.GachaResultItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class GachaService {

    private final MstGachaBannerRepository bannerRepository;
    private final MstGachaPoolRepository poolRepository;
    private final MstCharacterRepository characterRepository;
    private final UserGachaHistoryRepository gachaHistoryRepository;
    private final UserCharacterRepository userCharacterRepository;
    private final UserAccountRepository userAccountRepository;
    private final UserCurrencyRepository currencyRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String GACHA_LOCK_KEY = "gacha:lock:";
    private static final int SSR_PITY_THRESHOLD = 80;
    private static final int SR_PITY_THRESHOLD = 10;

    /**
     * 소환 실행 (1회 또는 10연차)
     */
    @Transactional
    public GachaResponse.PullResult pull(Long userId, Long bannerId, String pullType) {
        // 중복 요청 방지
        String lockKey = GACHA_LOCK_KEY + userId;
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, "1", 3, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(acquired)) {
            throw new GameException(ErrorCode.DUPLICATE_REQUEST);
        }

        try {
            // 배너 유효성 검증
            MstGachaBanner banner = bannerRepository.findById(bannerId)
                    .orElseThrow(() -> new GameException(ErrorCode.BANNER_NOT_FOUND));
            if (!banner.isAvailable()) {
                throw new GameException(ErrorCode.BANNER_EXPIRED);
            }

            // 소환 횟수 결정
            int pullCount = "TEN".equals(pullType) ? 10 : 1;

            // 재화 차감 (1회: 보석 300, 10연: 보석 2700)
            long gemCost = pullCount == 10 ? 2700L : 300L;
            UserCurrency currency = currencyRepository.findById(userId)
                    .orElseThrow(() -> new GameException(ErrorCode.ACCOUNT_NOT_FOUND));
            if (!currency.spendGems(gemCost)) {
                throw new GameException(ErrorCode.INSUFFICIENT_GEM);
            }

            // 소환 풀 로드
            List<MstGachaPool> pool = poolRepository.findAllByBannerId(bannerId);
            if (pool.isEmpty()) {
                throw new GameException(ErrorCode.BANNER_NOT_FOUND);
            }

            // 현재 천장 카운트 조회
            int currentPity = gachaHistoryRepository.findCurrentPityCount(userId, bannerId);

            // 소환 실행
            List<GachaResultItem> results = new ArrayList<>();
            for (int i = 0; i < pullCount; i++) {
                currentPity++;
                GachaResultItem result = rollOnce(pool, banner, currentPity);

                // SSR 나오면 천장 리셋
                if ("SSR".equals(result.getRarity())) {
                    int pityBefore = currentPity;
                    currentPity = 0;
                    result = GachaResultItem.builder()
                            .rewardType(result.getRewardType())
                            .rewardTargetId(result.getRewardTargetId())
                            .rarity(result.getRarity())
                            .name(result.getName())
                            .isNew(result.isNew())
                            .pityCount(0)
                            .build();
                }

                // 캐릭터면 유저 데이터에 추가
                if ("CHARACTER".equals(result.getRewardType())) {
                    addCharacterToUser(userId, result.getRewardTargetId());
                    // 이미 보유 중이면 초월 재료로 표시
                    boolean alreadyOwned = userCharacterRepository
                            .existsByUserUserIdAndCharacterCharacterId(userId, result.getRewardTargetId());
                    if (alreadyOwned) {
                        result = GachaResultItem.builder()
                                .rewardType(result.getRewardType())
                                .rewardTargetId(result.getRewardTargetId())
                                .rarity(result.getRarity())
                                .name(result.getName())
                                .isNew(false)
                                .pityCount(result.getPityCount())
                                .build();
                    }
                }

                // 이력 저장
                saveHistory(userId, bannerId, pullType, result, currentPity);
                results.add(result);
            }

            log.info("소환 완료: userId={}, bannerId={}, count={}, gems={}", 
                     userId, bannerId, pullCount, gemCost);

            return GachaResponse.PullResult.builder()
                    .results(results)
                    .pityCount(currentPity)
                    .gemsSpent(gemCost)
                    .remainingGems(currency.getGemAmount())
                    .build();

        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    /**
     * 1회 소환 - 가중치 랜덤 + 천장 보정
     */
    private GachaResultItem rollOnce(List<MstGachaPool> pool, MstGachaBanner banner, int pityCount) {
        // 천장 도달 시 SSR 확정
        if (pityCount >= SSR_PITY_THRESHOLD) {
            List<MstGachaPool> ssrPool = pool.stream()
                    .filter(p -> "SSR".equals(p.getRarity()))
                    .toList();
            if (!ssrPool.isEmpty()) {
                return pickFromPool(ssrPool);
            }
        }

        // SR 천장 (10연 내 SR 이상 1개 보장은 클라이언트에서 처리)
        // 기본 가중치 랜덤
        return pickFromPool(pool);
    }

    /**
     * 가중치 기반 랜덤 선택
     */
    private GachaResultItem pickFromPool(List<MstGachaPool> pool) {
        int totalWeight = pool.stream().mapToInt(MstGachaPool::getWeightValue).sum();
        int roll = ThreadLocalRandom.current().nextInt(totalWeight);

        int cumulative = 0;
        for (MstGachaPool entry : pool) {
            cumulative += entry.getWeightValue();
            if (roll < cumulative) {
                String name = resolveName(entry.getRewardType(), entry.getRewardTargetId());
                return GachaResultItem.builder()
                        .rewardType(entry.getRewardType())
                        .rewardTargetId(entry.getRewardTargetId())
                        .rarity(entry.getRarity())
                        .name(name)
                        .isNew(true)
                        .pityCount(0)
                        .build();
            }
        }

        // fallback (마지막 항목)
        MstGachaPool last = pool.get(pool.size() - 1);
        return GachaResultItem.builder()
                .rewardType(last.getRewardType())
                .rewardTargetId(last.getRewardTargetId())
                .rarity(last.getRarity())
                .name(resolveName(last.getRewardType(), last.getRewardTargetId()))
                .isNew(true)
                .pityCount(0)
                .build();
    }

    private String resolveName(String rewardType, Long targetId) {
        if ("CHARACTER".equals(rewardType)) {
            return characterRepository.findById(targetId)
                    .map(MstCharacter::getName)
                    .orElse("알 수 없음");
        }
        return "아이템 #" + targetId;
    }

    private void addCharacterToUser(Long userId, Long characterId) {
        boolean exists = userCharacterRepository
                .existsByUserUserIdAndCharacterCharacterId(userId, characterId);
        if (exists) {
            // 이미 보유: 초월 +1
            userCharacterRepository
                    .findByUserUserIdAndCharacterCharacterId(userId, characterId)
                    .ifPresent(UserCharacter::addTranscendence);
        } else {
            // 신규 획득
            UserAccount user = userAccountRepository.findById(userId)
                    .orElseThrow(() -> new GameException(ErrorCode.ACCOUNT_NOT_FOUND));
            MstCharacter character = characterRepository.findById(characterId)
                    .orElseThrow(() -> new GameException(ErrorCode.CHARACTER_NOT_FOUND));
            UserCharacter newChar = UserCharacter.builder()
                    .user(user)
                    .character(character)
                    .build();
            userCharacterRepository.save(newChar);
        }
    }

    private void saveHistory(Long userId, Long bannerId, String pullType,
                             GachaResultItem result, int pityAfter) {
        UserGachaHistory history = UserGachaHistory.builder()
                .userId(userId)
                .bannerId(bannerId)
                .pullType(pullType)
                .rewardType(result.getRewardType())
                .rewardTargetId(result.getRewardTargetId())
                .rarity(result.getRarity())
                .pityBeforeCount(pityAfter - 1)
                .pityAfterCount(pityAfter)
                .createdAt(LocalDateTime.now())
                .build();
        gachaHistoryRepository.save(history);
    }
}
