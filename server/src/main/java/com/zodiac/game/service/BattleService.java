package com.zodiac.game.service;

import com.zodiac.game.common.exception.GameException;
import com.zodiac.game.common.exception.GameException.ErrorCode;
import com.zodiac.game.domain.entity.*;
import com.zodiac.game.domain.repository.*;
import com.zodiac.game.dto.response.BattleResponse;
import com.zodiac.game.dto.response.BattleResponse.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BattleService {

    private final UserCharacterRepository userCharacterRepository;
    private final UserStageProgressRepository stageProgressRepository;
    private final UserIdleRewardRepository idleRewardRepository;
    private final UserCurrencyRepository currencyRepository;
    private final MstStageRepository stageRepository;
    private final MstCharacterRepository characterRepository;
    private final UserTeamPresetRepository teamPresetRepository;

    // ── 오행 상성 테이블 (공격 → 방어: 배율) ──
    // 목→토 강, 토→수 강, 수→화 강, 화→금 강, 금→목 강
    private static final Map<String, Map<String, Double>> ELEMENT_TABLE = Map.of(
        "WOOD",  Map.of("EARTH", 1.3, "METAL", 0.7, "FIRE", 1.0, "WATER", 1.0, "WOOD", 1.0),
        "FIRE",  Map.of("METAL", 1.3, "WATER", 0.7, "WOOD", 1.0, "EARTH", 1.0, "FIRE", 1.0),
        "EARTH", Map.of("WATER", 1.3, "WOOD", 0.7, "FIRE", 1.0, "METAL", 1.0, "EARTH", 1.0),
        "METAL", Map.of("WOOD", 1.3, "FIRE", 0.7, "WATER", 1.0, "EARTH", 1.0, "METAL", 1.0),
        "WATER", Map.of("FIRE", 1.3, "EARTH", 0.7, "WOOD", 1.0, "METAL", 1.0, "WATER", 1.0)
    );

    // 삼합 보너스 조합 (지지 기준)
    private static final List<Set<String>> SAMHAP_GROUPS = List.of(
        Set.of("RAT", "DRAGON", "MONKEY"),       // 자-진-신 (수국)
        Set.of("OX", "SNAKE", "ROOSTER"),         // 축-사-유 (금국)
        Set.of("TIGER", "HORSE", "DOG"),          // 인-오-술 (화국)
        Set.of("RABBIT", "SHEEP", "PIG")          // 묘-미-해 (목국)
    );

    /**
     * 스테이지 전투 시뮬레이션
     */
    @Transactional
    public BattleResult simulateBattle(Long userId, Long stageId) {
        // 스테이지 검증
        MstStage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new GameException(ErrorCode.STAGE_NOT_FOUND));

        // 유저 팀 로드
        List<UserCharacter> team = loadUserTeam(userId);
        if (team.isEmpty()) {
            throw new GameException(ErrorCode.CHARACTER_NOT_OWNED);
        }

        // 팀 전투력 계산
        long teamPower = calculateTeamPower(team);
        double synergyBonus = calculateSynergyBonus(team);
        long effectiveTeamPower = (long)(teamPower * (1.0 + synergyBonus));

        // 전투 시뮬레이션 (턴제 간소화)
        List<BattleTurnLog> turnLogs = new ArrayList<>();
        double teamHp = team.stream()
                .mapToDouble(uc -> calculateStat(uc, "HP"))
                .sum();
        double enemyHp = stage.getRecommendedPower() * 2.5;
        double originalEnemyHp = enemyHp;

        int turn = 0;
        int maxTurns = 30;
        boolean victory = false;

        while (turn < maxTurns && teamHp > 0 && enemyHp > 0) {
            turn++;

            // 아군 공격 페이즈
            for (UserCharacter uc : team) {
                if (enemyHp <= 0) break;

                MstCharacter mst = uc.getCharacter();
                double attack = calculateStat(uc, "ATK");
                double critRate = mst.getCritRate().doubleValue() / 100.0;
                double critDmg = mst.getCritDamage().doubleValue() / 100.0;

                // 오행 상성 배율
                double elementMult = getElementMultiplier(mst.getElementType(), "EARTH"); // 적 기본 속성: 토

                // 크리티컬 판정
                boolean isCrit = ThreadLocalRandom.current().nextDouble() < critRate;
                double finalDamage = attack * elementMult * (isCrit ? critDmg : 1.0);

                // 스킬 배율 적용 (평균 1.5배)
                finalDamage *= 1.5;

                enemyHp -= finalDamage;

                turnLogs.add(BattleTurnLog.builder()
                        .turn(turn)
                        .actorName(mst.getName())
                        .action(isCrit ? "치명타 공격" : "공격")
                        .damage((long) finalDamage)
                        .isCritical(isCrit)
                        .build());
            }

            // 적 반격 (간소화)
            if (enemyHp > 0) {
                double enemyDamage = stage.getRecommendedPower() * 0.3;
                teamHp -= enemyDamage;

                turnLogs.add(BattleTurnLog.builder()
                        .turn(turn)
                        .actorName("적 [" + stage.getName() + "]")
                        .action("반격")
                        .damage((long) enemyDamage)
                        .isCritical(false)
                        .build());
            }
        }

        victory = enemyHp <= 0;

        // 승리 시 보상 처리
        List<BattleRewardItem> rewards = new ArrayList<>();
        if (victory) {
            rewards = processVictoryRewards(userId, stage);

            // 스테이지 진행 업데이트
            stageProgressRepository.findById(userId).ifPresent(progress -> {
                progress.clearStage(stageId);
            });

            // 방치 보상 기준 스테이지 갱신
            idleRewardRepository.findById(userId).ifPresent(idle -> {
                if (idle.getBaseStageId() == null || stageId > idle.getBaseStageId()) {
                    idle.updateBaseStage(stageId);
                }
            });
        }

        log.info("전투 결과: userId={}, stage={}, victory={}, turns={}, power={}", 
                 userId, stageId, victory, turn, effectiveTeamPower);

        return BattleResult.builder()
                .stageId(stageId)
                .stageName(stage.getName())
                .victory(victory)
                .totalTurns(turn)
                .teamPower(effectiveTeamPower)
                .recommendedPower(stage.getRecommendedPower())
                .synergyBonus(synergyBonus)
                .turnLogs(turnLogs.size() > 20 ? turnLogs.subList(0, 20) : turnLogs)
                .rewards(rewards)
                .build();
    }

    /**
     * 유저 메인 팀 로드
     */
    private List<UserCharacter> loadUserTeam(Long userId) {
        Optional<UserTeamPreset> mainTeam = teamPresetRepository.findByUserIdAndIsMainTrue(userId);

        if (mainTeam.isPresent()) {
            UserTeamPreset preset = mainTeam.get();
            List<Long> slotIds = List.of(
                preset.getSlot1UserCharacterId(),
                preset.getSlot2UserCharacterId(),
                preset.getSlot3UserCharacterId(),
                preset.getSlot4UserCharacterId(),
                preset.getSlot5UserCharacterId()
            ).stream().filter(Objects::nonNull).toList();

            if (!slotIds.isEmpty()) {
                return slotIds.stream()
                        .map(id -> userCharacterRepository.findById(id).orElse(null))
                        .filter(Objects::nonNull)
                        .toList();
            }
        }

        // 메인 팀이 없으면 보유 캐릭터 중 상위 5명
        return userCharacterRepository.findAllWithCharacterByUserId(userId).stream()
                .sorted(Comparator.comparingInt(UserCharacter::getLevel).reversed())
                .limit(5)
                .toList();
    }

    /**
     * 팀 전투력 계산
     */
    private long calculateTeamPower(List<UserCharacter> team) {
        return team.stream()
                .mapToLong(uc -> {
                    double hp = calculateStat(uc, "HP");
                    double atk = calculateStat(uc, "ATK");
                    double def = calculateStat(uc, "DEF");
                    return (long)(hp * 0.3 + atk * 1.5 + def * 1.0);
                })
                .sum();
    }

    /**
     * 스탯 계산 (레벨 + 승급 보정)
     */
    private double calculateStat(UserCharacter uc, String statType) {
        MstCharacter mst = uc.getCharacter();
        double levelMult = 1.0 + (uc.getLevel() - 1) * 0.02;
        double promotionMult = 1.0 + uc.getPromotion() * 0.1;

        return switch (statType) {
            case "HP" -> mst.getBaseHp() * levelMult * promotionMult;
            case "ATK" -> mst.getBaseAttack() * levelMult * promotionMult;
            case "DEF" -> mst.getBaseDefense() * levelMult * promotionMult;
            default -> 0;
        };
    }

    /**
     * 오행 상성 배율 조회
     */
    private double getElementMultiplier(String attackerElement, String defenderElement) {
        return ELEMENT_TABLE
                .getOrDefault(attackerElement, Map.of())
                .getOrDefault(defenderElement, 1.0);
    }

    /**
     * 삼합 시너지 보너스 계산
     */
    private double calculateSynergyBonus(List<UserCharacter> team) {
        Set<String> zodiacTypes = team.stream()
                .map(uc -> uc.getCharacter().getZodiacType())
                .collect(Collectors.toSet());

        double bonus = 0.0;

        // 삼합 완성 시 15% 보너스
        for (Set<String> group : SAMHAP_GROUPS) {
            long matchCount = zodiacTypes.stream().filter(group::contains).count();
            if (matchCount >= 3) {
                bonus += 0.15;
            } else if (matchCount == 2) {
                bonus += 0.05; // 삼합 2/3 시 5%
            }
        }

        // 같은 속성 3인 이상: 추가 10%
        Map<String, Long> elementCounts = team.stream()
                .collect(Collectors.groupingBy(
                        uc -> uc.getCharacter().getElementType(),
                        Collectors.counting()));
        if (elementCounts.values().stream().anyMatch(c -> c >= 3)) {
            bonus += 0.10;
        }

        return bonus;
    }

    /**
     * 승리 보상 처리
     */
    private List<BattleRewardItem> processVictoryRewards(Long userId, MstStage stage) {
        List<BattleRewardItem> rewards = new ArrayList<>();
        UserCurrency currency = currencyRepository.findById(userId)
                .orElseThrow(() -> new GameException(ErrorCode.ACCOUNT_NOT_FOUND));

        // 골드 보상
        long gold = stage.getIdleGoldPerMin() * 30L;
        currency.addGold(gold);
        rewards.add(new BattleRewardItem("GOLD", gold));

        // 성장석 보상
        long growthStone = stage.getIdleExpPerMin() * 15L;
        currency.addGrowthStone(growthStone);
        rewards.add(new BattleRewardItem("GROWTH_STONE", growthStone));

        return rewards;
    }
}
