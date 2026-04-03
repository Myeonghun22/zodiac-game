package com.zodiac.game.domain.repository;

import com.zodiac.game.domain.entity.UserMail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserMailRepository extends JpaRepository<UserMail, Long> {

    List<UserMail> findAllByUserIdAndIsClaimedFalseAndIsDeletedFalseOrderByCreatedAtDesc(Long userId);

    int countByUserIdAndIsClaimedFalseAndIsDeletedFalse(Long userId);
}
