package com.zodiac.game.domain.repository;

import com.zodiac.game.domain.entity.UserStageProgress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserStageProgressRepository extends JpaRepository<UserStageProgress, Long> {
}
