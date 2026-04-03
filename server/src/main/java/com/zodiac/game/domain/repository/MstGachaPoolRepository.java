package com.zodiac.game.domain.repository;

import com.zodiac.game.domain.entity.MstGachaPool;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MstGachaPoolRepository extends JpaRepository<MstGachaPool, Long> {

    List<MstGachaPool> findAllByBannerId(Long bannerId);
}
