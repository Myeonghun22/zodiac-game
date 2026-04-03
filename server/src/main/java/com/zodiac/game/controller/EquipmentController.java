package com.zodiac.game.controller;

import com.zodiac.game.common.response.ApiResponse;
import com.zodiac.game.dto.request.GameRequest;
import com.zodiac.game.dto.response.EquipmentResponse;
import com.zodiac.game.service.EquipmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "장비", description = "장비 장착 / 강화 / 해제")
@RestController
@RequestMapping("/v1/equipments")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    @Operation(summary = "보유 장비 목록")
    @GetMapping
    public ApiResponse<List<EquipmentResponse.EquipmentInfo>> getEquipments(
            @AuthenticationPrincipal Long userId) {
        return ApiResponse.ok(equipmentService.getEquipments(userId));
    }

    @Operation(summary = "장비 장착", description = "캐릭터에 장비를 장착합니다. 같은 슬롯의 기존 장비는 자동 해제됩니다.")
    @PostMapping("/{userEquipmentId}/equip")
    public ApiResponse<EquipmentResponse.EquipResult> equip(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long userEquipmentId,
            @Valid @RequestBody GameRequest.EquipRequest request) {
        return ApiResponse.ok(
                equipmentService.equip(userId, userEquipmentId, request.getUserCharacterId()));
    }

    @Operation(summary = "장비 해제")
    @PostMapping("/{userEquipmentId}/unequip")
    public ApiResponse<EquipmentResponse.EquipResult> unequip(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long userEquipmentId) {
        return ApiResponse.ok(equipmentService.unequip(userId, userEquipmentId));
    }

    @Operation(summary = "장비 강화", description = "골드를 소모하여 장비를 강화합니다. 실패 없는 구조.")
    @PostMapping("/{userEquipmentId}/enhance")
    public ApiResponse<EquipmentResponse.EnhanceResult> enhance(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long userEquipmentId,
            @Valid @RequestBody GameRequest.EnhanceRequest request) {
        return ApiResponse.ok(
                equipmentService.enhance(userId, userEquipmentId, request.getLevelCount()));
    }
}
