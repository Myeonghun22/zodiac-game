package com.zodiac.game.domain.repository;

import com.zodiac.game.domain.entity.UserCharacter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserCharacterRepository extends JpaRepository<UserCharacter, Long> {

    List<UserCharacter> findAllByUserUserId(Long userId);

    Optional<UserCharacter> findByUserUserIdAndCharacterCharacterId(Long userId, Long characterId);

    @Query("SELECT uc FROM UserCharacter uc JOIN FETCH uc.character WHERE uc.user.userId = :userId")
    List<UserCharacter> findAllWithCharacterByUserId(@Param("userId") Long userId);

    boolean existsByUserUserIdAndCharacterCharacterId(Long userId, Long characterId);
}
