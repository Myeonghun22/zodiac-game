package com.zodiac.game.domain.repository;

import com.zodiac.game.domain.entity.UserGachaHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserGachaHistoryRepository extends JpaRepository<UserGachaHistory, Long> {

    @Query("SELECT COALESCE(MAX(h.pityAfterCount), 0) FROM UserGachaHistory h " +
           "WHERE h.userId = :userId AND h.bannerId = :bannerId")
    int findCurrentPityCount(@Param("userId") Long userId, @Param("bannerId") Long bannerId);
}
