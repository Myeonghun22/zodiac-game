package com.zodiac.game.domain.repository;

import com.zodiac.game.domain.entity.MstGachaBanner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MstGachaBannerRepository extends JpaRepository<MstGachaBanner, Long> {

    List<MstGachaBanner> findAllByIsActiveTrue();
}
