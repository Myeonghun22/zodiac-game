package com.zodiac.game.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class AuthRequest {

    @Getter
    @NoArgsConstructor
    public static class Login {
        @NotBlank(message = "loginType은 필수입니다")
        private String loginType;     // GOOGLE, APPLE, GUEST

        @NotBlank(message = "accessToken은 필수입니다")
        private String accessToken;   // 외부 인증 토큰 또는 게스트 UUID
    }

    @Getter
    @NoArgsConstructor
    public static class GuestLogin {
        private String deviceId;      // 디바이스 고유 ID (선택)
    }
}
