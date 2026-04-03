package com.zodiac.game.service;

import com.zodiac.game.common.exception.GameException;
import com.zodiac.game.common.exception.GameException.ErrorCode;
import com.zodiac.game.domain.entity.*;
import com.zodiac.game.domain.repository.*;
import com.zodiac.game.dto.response.EquipmentResponse;
import com.zodiac.game.dto.response.EquipmentResponse.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final UserEquipmentRepository userEquipmentRepository;
    private final UserCharacterRepository userCharacterRepository;
    private final UserCurrencyRepository currencyRepository;
    private final MstEquipmentRepository equipmentRepository;

    // 강화 비용: 레벨 * 200 골드
    private static final long ENHANCE_GOLD_PER_LEVEL = 200L;
    private static final int MAX_ENHANCE_LEVEL = 50;

    /**
     * 장비 장착
     */
    @Transactional
    public EquipResult equip(Long userId, Long userEquipmentId, Long userCharacterId) {
        UserEquipment equipment = userEquipmentRepository.findById(userEquipmentId)
                .orElseThrow(() -> new GameException(ErrorCode.EQUIPMENT_NOT_FOUND));

        if (!equipment.getUserId().equals(userId)) {
            throw new GameException(ErrorCode.EQUIPMENT_NOT_FOUND);
        }

        UserCharacter character = userCharacterRepository.findById(userCharacterId)
                .orElseThrow(() -> new GameException(ErrorCode.CHARACTER_NOT_FOUND));

        if (!character.getUser().getUserId().equals(userId)) {
            throw new GameException(ErrorCode.CHARACTER_NOT_OWNED);
        }

        // 같은 슬롯에 이미 장착된 장비가 있으면 해제
        userEquipmentRepository
                .findByEquippedUserCharacterIdAndSlotType(userCharacterId, equipment.getSlotType())
                .ifPresent(existing -> {
                    existing.unequip();
                });

        // 이 장비가 다른 캐릭터에 장착되어 있으면 해제
        if (equipment.getIsEquipped()) {
            equipment.unequip();
        }

        // 장착
        equipment.equipTo(userCharacterId);

        log.info("장비 장착: userId={}, equipment={}, character={}", 
                 userId, userEquipmentId, userCharacterId);

        return EquipResult.builder()
                .userEquipmentId(userEquipmentId)
                .equippedCharacterId(userCharacterId)
                .slotType(equipment.getSlotType())
                .message("장착 완료")
                .build();
    }

    /**
     * 장비 해제
     */
    @Transactional
    public EquipResult unequip(Long userId, Long userEquipmentId) {
        UserEquipment equipment = userEquipmentRepository.findById(userEquipmentId)
                .orElseThrow(() -> new GameException(ErrorCode.EQUIPMENT_NOT_FOUND));

        if (!equipment.getUserId().equals(userId)) {
            throw new GameException(ErrorCode.EQUIPMENT_NOT_FOUND);
        }

        Long previousCharacterId = equipment.getEquippedUserCharacterId();
        equipment.unequip();

        return EquipResult.builder()
                .userEquipmentId(userEquipmentId)
                .equippedCharacterId(null)
                .slotType(equipment.getSlotType())
                .message("해제 완료")
                .build();
    }

    /**
     * 장비 강화 (실패 없는 구조)
     */
    @Transactional
    public EnhanceResult enhance(Long userId, Long userEquipmentId, int levelCount) {
        UserEquipment equipment = userEquipmentRepository.findById(userEquipmentId)
                .orElseThrow(() -> new GameException(ErrorCode.EQUIPMENT_NOT_FOUND));

        if (!equipment.getUserId().equals(userId)) {
            throw new GameException(ErrorCode.EQUIPMENT_NOT_FOUND);
        }

        int currentLevel = equipment.getLevel();
        if (currentLevel >= MAX_ENHANCE_LEVEL) {
            throw new GameException(ErrorCode.CHARACTER_MAX_LEVEL); // 장비도 같은 에러 사용
        }

        int actualLevels = Math.min(levelCount, MAX_ENHANCE_LEVEL - currentLevel);
        long goldCost = 0;
        for (int i = 0; i < actualLevels; i++) {
            goldCost += (currentLevel + i + 1) * ENHANCE_GOLD_PER_LEVEL;
        }

        UserCurrency currency = currencyRepository.findById(userId)
                .orElseThrow(() -> new GameException(ErrorCode.ACCOUNT_NOT_FOUND));

        if (!currency.spendGold(goldCost)) {
            throw new GameException(ErrorCode.INSUFFICIENT_GOLD);
        }

        equipment.enhance(actualLevels);

        log.info("장비 강화: userId={}, equipment={}, {}→{}, gold={}", 
                 userId, userEquipmentId, currentLevel, equipment.getLevel(), goldCost);

        return EnhanceResult.builder()
                .userEquipmentId(userEquipmentId)
                .beforeLevel(currentLevel)
                .afterLevel(equipment.getLevel())
                .goldSpent(goldCost)
                .build();
    }

    /**
     * 보유 장비 목록
     */
    @Transactional(readOnly = true)
    public List<EquipmentInfo> getEquipments(Long userId) {
        return userEquipmentRepository.findAllByUserId(userId).stream()
                .map(this::toEquipmentInfo)
                .collect(Collectors.toList());
    }

    private EquipmentInfo toEquipmentInfo(UserEquipment ue) {
        MstEquipment mst = equipmentRepository.findById(ue.getEquipmentId()).orElse(null);

        double levelMult = 1.0 + ue.getLevel() * 0.05;
        int hp = mst != null ? (int)(mst.getBaseHp() * levelMult) : 0;
        int atk = mst != null ? (int)(mst.getBaseAttack() * levelMult) : 0;
        int def = mst != null ? (int)(mst.getBaseDefense() * levelMult) : 0;

        return EquipmentInfo.builder()
                .userEquipmentId(ue.getUserEquipmentId())
                .equipmentId(ue.getEquipmentId())
                .name(mst != null ? mst.getName() : "알 수 없음")
                .slotType(ue.getSlotType())
                .rarity(mst != null ? mst.getRarity() : "COMMON")
                .level(ue.getLevel())
                .isEquipped(ue.getIsEquipped())
                .equippedCharacterId(ue.getEquippedUserCharacterId())
                .hp(hp)
                .attack(atk)
                .defense(def)
                .build();
    }
}
