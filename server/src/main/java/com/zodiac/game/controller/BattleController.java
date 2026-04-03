package com.zodiac.game.controller;

import com.zodiac.game.common.response.ApiResponse;
import com.zodiac.game.dto.request.GameRequest;
import com.zodiac.game.dto.response.BattleResponse;
import com.zodiac.game.service.BattleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "전투", description = "스테이지 전투 시뮬레이션")
@RestController
@RequestMapping("/v1/stages")
@RequiredArgsConstructor
public class BattleController {

    private final BattleService battleService;

    @Operation(summary = "전투 시작", description = "스테이지 전투를 시뮬레이션합니다. 오행 상성, 삼합 시너지, 크리티컬 적용.")
    @PostMapping("/battle")
    public ApiResponse<BattleResponse.BattleResult> battle(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody GameRequest.BattleStart request) {
        return ApiResponse.ok(battleService.simulateBattle(userId, request.getStageId()));
    }
}
