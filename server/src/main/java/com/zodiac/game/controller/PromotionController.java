package com.zodiac.game.controller;

import com.zodiac.game.common.response.ApiResponse;
import com.zodiac.game.dto.response.CharacterResponse;
import com.zodiac.game.service.PromotionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "캐릭터", description = "캐릭터 조회 / 성장")
@RestController
@RequestMapping("/v1/characters")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;

    @Operation(summary = "캐릭터 승급", description = "레벨 조건 충족 시 골드+승급석으로 승급. 스탯 10% 증가.")
    @PostMapping("/{userCharacterId}/promote")
    public ApiResponse<CharacterResponse.LevelUpResult> promote(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long userCharacterId) {
        return ApiResponse.ok(promotionService.promote(userId, userCharacterId));
    }
}
