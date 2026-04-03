package com.zodiac.game.service;

import com.zodiac.game.common.exception.GameException;
import com.zodiac.game.common.exception.GameException.ErrorCode;
import com.zodiac.game.common.security.JwtTokenProvider;
import com.zodiac.game.domain.entity.*;
import com.zodiac.game.domain.repository.*;
import com.zodiac.game.dto.request.AuthRequest;
import com.zodiac.game.dto.response.AuthResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserCurrencyRepository userCurrencyRepository;
    private final UserIdleRewardRepository userIdleRewardRepository;
    private final UserStageProgressRepository userStageProgressRepository;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 게스트 로그인 - 신규면 계정 생성 + 초기 데이터 세팅
     */
    @Transactional
    public AuthResponse.TokenInfo guestLogin(AuthRequest.GuestLogin request) {
        String guestKey = (request != null && request.getDeviceId() != null)
                ? request.getDeviceId()
                : UUID.randomUUID().toString();

        var existingAccount = userAccountRepository
                .findByLoginTypeAndLoginKey("GUEST", guestKey);

        if (existingAccount.isPresent()) {
            // 기존 계정 로그인
            UserAccount account = existingAccount.get();
            if (!account.isNormal()) {
                throw new GameException(ErrorCode.ACCOUNT_BANNED);
            }
            account.updateLastLogin();
            return buildTokenResponse(account.getUserId(), false);
        }

        // 신규 계정 생성
        UserAccount newAccount = UserAccount.builder()
                .loginType("GUEST")
                .loginKey(guestKey)
                .build();
        userAccountRepository.save(newAccount);

        initializeNewUser(newAccount);
        newAccount.updateLastLogin();

        log.info("새 게스트 계정 생성: userId={}", newAccount.getUserId());
        return buildTokenResponse(newAccount.getUserId(), true);
    }

    /**
     * 외부 로그인 (Google/Apple) - MVP에서는 토큰 검증 생략
     */
    @Transactional
    public AuthResponse.TokenInfo login(AuthRequest.Login request) {
        // TODO: Phase 2에서 실제 OAuth 토큰 검증 추가
        String loginKey = request.getAccessToken(); // MVP: 토큰을 키로 사용

        var existingAccount = userAccountRepository
                .findByLoginTypeAndLoginKey(request.getLoginType(), loginKey);

        if (existingAccount.isPresent()) {
            UserAccount account = existingAccount.get();
            if (!account.isNormal()) {
                throw new GameException(ErrorCode.ACCOUNT_BANNED);
            }
            account.updateLastLogin();
            return buildTokenResponse(account.getUserId(), false);
        }

        UserAccount newAccount = UserAccount.builder()
                .loginType(request.getLoginType())
                .loginKey(loginKey)
                .build();
        userAccountRepository.save(newAccount);

        initializeNewUser(newAccount);
        newAccount.updateLastLogin();

        return buildTokenResponse(newAccount.getUserId(), true);
    }

    /**
     * 신규 유저 초기 데이터 생성
     */
    private void initializeNewUser(UserAccount account) {
        // 프로필
        UserProfile profile = UserProfile.builder()
                .user(account)
                .nickname("수호자#" + account.getUserId())
                .build();
        userProfileRepository.save(profile);

        // 재화 (스타터 보너스)
        UserCurrency currency = UserCurrency.builder()
                .user(account)
                .goldAmount(10000L)
                .gemAmount(500L)
                .normalTicketAmount(10L)
                .premiumTicketAmount(3L)
                .build();
        userCurrencyRepository.save(currency);

        // 방치 보상
        UserIdleReward idleReward = UserIdleReward.builder()
                .user(account)
                .baseStageId(1L)    // 1스테이지부터
                .bonusRate(BigDecimal.ONE)
                .build();
        userIdleRewardRepository.save(idleReward);

        // 스테이지 진행
        UserStageProgress stageProgress = UserStageProgress.builder()
                .user(account)
                .currentStageId(1L)
                .build();
        userStageProgressRepository.save(stageProgress);
    }

    private AuthResponse.TokenInfo buildTokenResponse(Long userId, boolean isNewUser) {
        return AuthResponse.TokenInfo.builder()
                .userId(userId)
                .accessToken(jwtTokenProvider.createAccessToken(userId))
                .refreshToken(jwtTokenProvider.createRefreshToken(userId))
                .isNewUser(isNewUser)
                .build();
    }
}
