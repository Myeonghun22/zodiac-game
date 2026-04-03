package com.zodiac.game.controller;

import com.zodiac.game.common.response.ApiResponse;
import com.zodiac.game.dto.response.IdleRewardResponse;
import com.zodiac.game.service.IdleRewardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "방치 보상", description = "방치 보상 수령")
@RestController
@RequestMapping("/v1/idle-rewards")
@RequiredArgsConstructor
public class IdleRewardController {

    private final IdleRewardService idleRewardService;

    @Operation(summary = "방치 보상 수령", description = "누적된 방치 보상을 수령합니다. 중복 요청은 Redis lock으로 방지됩니다.")
    @PostMapping("/claim")
    public ApiResponse<IdleRewardResponse.ClaimResult> claimReward(
            @AuthenticationPrincipal Long userId) {
        return ApiResponse.ok(idleRewardService.claimReward(userId));
    }
}
