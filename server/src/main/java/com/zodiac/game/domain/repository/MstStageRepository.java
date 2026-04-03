package com.zodiac.game.domain.repository;

import com.zodiac.game.domain.entity.MstStage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MstStageRepository extends JpaRepository<MstStage, Long> {

    Optional<MstStage> findByChapterNoAndStageNo(int chapterNo, int stageNo);
}
