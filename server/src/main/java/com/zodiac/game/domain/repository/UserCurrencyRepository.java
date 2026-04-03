package com.zodiac.game.domain.repository;

import com.zodiac.game.domain.entity.UserCurrency;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserCurrencyRepository extends JpaRepository<UserCurrency, Long> {
}
