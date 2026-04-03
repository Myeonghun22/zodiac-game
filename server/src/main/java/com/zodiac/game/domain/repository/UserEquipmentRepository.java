package com.zodiac.game.domain.repository;

import com.zodiac.game.domain.entity.UserEquipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserEquipmentRepository extends JpaRepository<UserEquipment, Long> {

    List<UserEquipment> findAllByUserId(Long userId);

    Optional<UserEquipment> findByEquippedUserCharacterIdAndSlotType(Long userCharacterId, String slotType);

    List<UserEquipment> findAllByEquippedUserCharacterId(Long userCharacterId);
}
