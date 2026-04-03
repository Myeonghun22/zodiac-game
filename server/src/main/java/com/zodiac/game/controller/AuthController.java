package com.zodiac.game.controller;

import com.zodiac.game.common.response.ApiResponse;
import com.zodiac.game.dto.request.AuthRequest;
import com.zodiac.game.dto.response.AuthResponse;
import com.zodiac.game.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "인증", description = "로그인 / 회원가입")
@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "게스트 로그인", description = "게스트 계정으로 로그인합니다. 신규 유저는 자동 가입됩니다.")
    @PostMapping("/guest")
    public ApiResponse<AuthResponse.TokenInfo> guestLogin(
            @RequestBody(required = false) AuthRequest.GuestLogin request) {
        return ApiResponse.ok(authService.guestLogin(request));
    }

    @Operation(summary = "외부 계정 로그인", description = "Google/Apple 계정으로 로그인합니다.")
    @PostMapping("/login")
    public ApiResponse<AuthResponse.TokenInfo> login(
            @Valid @RequestBody AuthRequest.Login request) {
        return ApiResponse.ok(authService.login(request));
    }
}
