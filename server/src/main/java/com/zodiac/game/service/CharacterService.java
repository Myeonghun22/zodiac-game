package com.zodiac.game.service;

import com.zodiac.game.common.exception.GameException;
import com.zodiac.game.common.exception.GameException.ErrorCode;
import com.zodiac.game.domain.entity.MstCharacter;
import com.zodiac.game.domain.entity.UserCharacter;
import com.zodiac.game.domain.entity.UserCurrency;
import com.zodiac.game.domain.repository.MstCharacterRepository;
import com.zodiac.game.domain.repository.UserCharacterRepository;
import com.zodiac.game.domain.repository.UserCurrencyRepository;
import com.zodiac.game.dto.response.CharacterResponse;
import com.zodiac.game.dto.response.CharacterResponse.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CharacterService {

    private final UserCharacterRepository userCharacterRepository;
    private final UserCurrencyRepository userCurrencyRepository;
    private final MstCharacterRepository mstCharacterRepository;

    private static final int MAX_LEVEL = 200;
    private static final long GOLD_PER_LEVEL = 500L;
    private static final long GROWTH_STONE_PER_LEVEL = 50L;

    /**
     * 보유 캐릭터 목록 (마스터 데이터 JOIN)
     */
    @Transactional(readOnly = true)
    public List<CharacterInfo> getOwnedCharacters(Long userId) {
        List<UserCharacter> userCharacters = userCharacterRepository
                .findAllWithCharacterByUserId(userId);

        return userCharacters.stream()
                .map(this::toCharacterInfo)
                .collect(Collectors.toList());
    }

    /**
     * 캐릭터 레벨업
     */
    @Transactional
    public LevelUpResult levelUp(Long userId, Long userCharacterId, int levelCount) {
        UserCharacter userChar = userCharacterRepository.findById(userCharacterId)
                .orElseThrow(() -> new GameException(ErrorCode.CHARACTER_NOT_FOUND));

        if (!userChar.getUser().getUserId().equals(userId)) {
            throw new GameException(ErrorCode.CHARACTER_NOT_OWNED);
        }

        int currentLevel = userChar.getLevel();
        if (currentLevel >= MAX_LEVEL) {
            throw new GameException(ErrorCode.CHARACTER_MAX_LEVEL);
        }

        // 실제 가능한 레벨업 횟수 (최대 레벨 초과 방지)
        int actualLevels = Math.min(levelCount, MAX_LEVEL - currentLevel);

        // 비용 계산
        long goldCost = GOLD_PER_LEVEL * actualLevels;
        long stoneCost = GROWTH_STONE_PER_LEVEL * actualLevels;

        // 재화 차감
        UserCurrency currency = userCurrencyRepository.findById(userId)
                .orElseThrow(() -> new GameException(ErrorCode.ACCOUNT_NOT_FOUND));

        if (!currency.spendGold(goldCost)) {
            throw new GameException(ErrorCode.INSUFFICIENT_GOLD);
        }
        if (!currency.spendGrowthStone(stoneCost)) {
            // 골드 롤백 (같은 트랜잭션이므로 자동)
            throw new GameException(ErrorCode.INSUFFICIENT_MATERIAL);
        }

        // 레벨업 적용
        userChar.levelUp(actualLevels, 0);

        return LevelUpResult.builder()
                .userCharacterId(userCharacterId)
                .beforeLevel(currentLevel)
                .afterLevel(userChar.getLevel())
                .goldSpent(goldCost)
                .growthStoneSpent(stoneCost)
                .build();
    }

    private CharacterInfo toCharacterInfo(UserCharacter uc) {
        MstCharacter mst = uc.getCharacter();

        // 스탯 계산 (레벨 보정: 레벨당 기본의 2% 증가)
        double levelMult = 1.0 + (uc.getLevel() - 1) * 0.02;
        CharacterStats stats = CharacterStats.builder()
                .hp((int)(mst.getBaseHp() * levelMult))
                .attack((int)(mst.getBaseAttack() * levelMult))
                .defense((int)(mst.getBaseDefense() * levelMult))
                .speed(mst.getBaseSpeed())
                .critRate(mst.getCritRate())
                .critDamage(mst.getCritDamage())
                .build();

        // 스킬 목록
        List<SkillInfo> skills = mst.getSkills().stream()
                .filter(s -> s.getIsActive() && s.getUnlockLevel() <= uc.getLevel())
                .map(s -> SkillInfo.builder()
                        .skillId(s.getSkillId())
                        .skillType(s.getSkillType())
                        .name(s.getName())
                        .description(s.getDescription())
                        .unlockLevel(s.getUnlockLevel())
                        .baseMultiplier(s.getBaseMultiplier())
                        .cooldownSec(s.getCooldownSec())
                        .build())
                .collect(Collectors.toList());

        return CharacterInfo.builder()
                .userCharacterId(uc.getUserCharacterId())
                .characterId(mst.getCharacterId())
                .code(mst.getCode())
                .name(mst.getName())
                .zodiacType(mst.getZodiacType())
                .rarity(mst.getRarity())
                .roleType(mst.getRoleType())
                .elementType(mst.getElementType())
                .positionType(mst.getPositionType())
                .level(uc.getLevel())
                .exp(uc.getExp())
                .promotion(uc.getPromotion())
                .transcendence(uc.getTranscendence())
                .awakening(uc.getAwakening())
                .stats(stats)
                .skills(skills)
                .build();
    }
}
