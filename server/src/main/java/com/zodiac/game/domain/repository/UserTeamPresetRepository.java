package com.zodiac.game.domain.repository;

import com.zodiac.game.domain.entity.UserTeamPreset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserTeamPresetRepository extends JpaRepository<UserTeamPreset, Long> {

    List<UserTeamPreset> findAllByUserId(Long userId);

    Optional<UserTeamPreset> findByUserIdAndPresetNo(Long userId, Integer presetNo);

    Optional<UserTeamPreset> findByUserIdAndIsMainTrue(Long userId);
}
