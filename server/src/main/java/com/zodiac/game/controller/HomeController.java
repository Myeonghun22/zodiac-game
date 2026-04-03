package com.zodiac.game.controller;

import com.zodiac.game.common.response.ApiResponse;
import com.zodiac.game.dto.response.HomeResponse;
import com.zodiac.game.service.HomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "홈", description = "메인 화면 데이터")
@RestController
@RequestMapping("/v1/home")
@RequiredArgsConstructor
public class HomeController {

    private final HomeService homeService;

    @Operation(summary = "홈 데이터 조회", description = "프로필, 재화, 방치보상 미리보기, 미읽은 우편 수를 반환합니다.")
    @GetMapping
    public ApiResponse<HomeResponse.HomeData> getHome(@AuthenticationPrincipal Long userId) {
        return ApiResponse.ok(homeService.getHomeData(userId));
    }
}
