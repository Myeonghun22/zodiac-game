package com.zodiac.game.controller;

import com.zodiac.game.common.response.ApiResponse;
import com.zodiac.game.dto.request.GameRequest;
import com.zodiac.game.dto.response.GachaResponse;
import com.zodiac.game.service.GachaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "소환", description = "가챠 소환 시스템")
@RestController
@RequestMapping("/v1/gacha")
@RequiredArgsConstructor
public class GachaController {

    private final GachaService gachaService;

    @Operation(summary = "소환 실행", description = "1회(SINGLE) 또는 10연(TEN) 소환. 보석 소모, 천장 시스템 적용.")
    @PostMapping("/pull")
    public ApiResponse<GachaResponse.PullResult> pull(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody GameRequest.GachaPull request) {
        return ApiResponse.ok(
                gachaService.pull(userId, request.getBannerId(), request.getPullType()));
    }
}
