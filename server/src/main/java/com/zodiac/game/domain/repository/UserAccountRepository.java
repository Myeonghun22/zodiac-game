package com.zodiac.game.domain.repository;

import com.zodiac.game.domain.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByLoginTypeAndLoginKey(String loginType, String loginKey);

    boolean existsByLoginTypeAndLoginKey(String loginType, String loginKey);
}
