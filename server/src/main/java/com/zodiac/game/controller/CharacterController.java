package com.zodiac.game.controller;

import com.zodiac.game.common.response.ApiResponse;
import com.zodiac.game.dto.request.CharacterRequest;
import com.zodiac.game.dto.response.CharacterResponse;
import com.zodiac.game.service.CharacterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "캐릭터", description = "캐릭터 조회 / 성장")
@RestController
@RequestMapping("/v1/characters")
@RequiredArgsConstructor
public class CharacterController {

    private final CharacterService characterService;

    @Operation(summary = "보유 캐릭터 목록", description = "유저가 보유한 모든 캐릭터를 스탯/스킬 포함하여 반환합니다.")
    @GetMapping
    public ApiResponse<List<CharacterResponse.CharacterInfo>> getCharacters(
            @AuthenticationPrincipal Long userId) {
        return ApiResponse.ok(characterService.getOwnedCharacters(userId));
    }

    @Operation(summary = "캐릭터 레벨업", description = "골드와 성장석을 소모하여 캐릭터를 레벨업합니다.")
    @PostMapping("/{userCharacterId}/level-up")
    public ApiResponse<CharacterResponse.LevelUpResult> levelUp(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long userCharacterId,
            @Valid @RequestBody CharacterRequest.LevelUp request) {
        return ApiResponse.ok(
                characterService.levelUp(userId, userCharacterId, request.getLevelCount()));
    }
}
