package com.zodiac.game.domain.repository;

import com.zodiac.game.domain.entity.MstCharacter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MstCharacterRepository extends JpaRepository<MstCharacter, Long> {

    Optional<MstCharacter> findByCode(String code);

    List<MstCharacter> findAllByIsActiveTrue();
}
