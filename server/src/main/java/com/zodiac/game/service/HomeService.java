package com.zodiac.game.service;

import com.zodiac.game.common.exception.GameException;
import com.zodiac.game.common.exception.GameException.ErrorCode;
import com.zodiac.game.domain.entity.*;
import com.zodiac.game.domain.repository.*;
import com.zodiac.game.dto.response.HomeResponse;
import com.zodiac.game.dto.response.HomeResponse.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HomeService {

    private final UserProfileRepository userProfileRepository;
    private final UserCurrencyRepository userCurrencyRepository;
    private final UserIdleRewardRepository userIdleRewardRepository;
    private final UserMailRepository userMailRepository;
    private final MstStageRepository mstStageRepository;

    @Transactional(readOnly = true)
    public HomeData getHomeData(Long userId) {
        UserProfile profile = userProfileRepository.findById(userId)
                .orElseThrow(() -> new GameException(ErrorCode.ACCOUNT_NOT_FOUND));

        UserCurrency currency = userCurrencyRepository.findById(userId)
                .orElseThrow(() -> new GameException(ErrorCode.ACCOUNT_NOT_FOUND));

        UserIdleReward idleReward = userIdleRewardRepository.findById(userId)
                .orElseThrow(() -> new GameException(ErrorCode.ACCOUNT_NOT_FOUND));

        int unreadMail = userMailRepository.countByUserIdAndIsClaimedFalseAndIsDeletedFalse(userId);

        return HomeData.builder()
                .profile(buildProfileInfo(profile))
                .currency(buildCurrencyInfo(currency))
                .idleReward(buildIdleRewardPreview(idleReward))
                .unreadMailCount(unreadMail)
                .build();
    }

    private ProfileInfo buildProfileInfo(UserProfile profile) {
        return ProfileInfo.builder()
                .userId(profile.getUserId())
                .nickname(profile.getNickname())
                .level(profile.getLevel())
                .exp(profile.getExp())
                .mainTeamPower(profile.getMainTeamPower())
                .currentStageId(profile.getCurrentStageId())
                .build();
    }

    public static CurrencyInfo buildCurrencyInfo(UserCurrency currency) {
        return CurrencyInfo.builder()
                .gold(currency.getGoldAmount())
                .gem(currency.getGemAmount())
                .growthStone(currency.getGrowthStoneAmount())
                .promotionStone(currency.getPromotionStoneAmount())
                .normalTicket(currency.getNormalTicketAmount())
                .premiumTicket(currency.getPremiumTicketAmount())
                .build();
    }

    private IdleRewardPreview buildIdleRewardPreview(UserIdleReward idleReward) {
        int accMinutes = idleReward.calculateAccumulatedMinutes();

        // 해당 스테이지의 분당 보상 조회
        List<RewardItem> rewards = new ArrayList<>();
        if (idleReward.getBaseStageId() != null) {
            mstStageRepository.findById(idleReward.getBaseStageId()).ifPresent(stage -> {
                long gold = (long) stage.getIdleGoldPerMin() * accMinutes;
                long exp = (long) stage.getIdleExpPerMin() * accMinutes;
                if (gold > 0) rewards.add(new RewardItem("GOLD", gold));
                if (exp > 0) rewards.add(new RewardItem("GROWTH_STONE", exp));
            });
        }

        return IdleRewardPreview.builder()
                .accumulatedMinutes(accMinutes)
                .maxIdleMinutes(idleReward.getMaxIdleMinutes())
                .rewards(rewards)
                .build();
    }
}
