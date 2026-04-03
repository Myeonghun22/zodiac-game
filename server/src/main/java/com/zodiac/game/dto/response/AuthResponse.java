package com.zodiac.game.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

public class AuthResponse {

    @Getter
    @Builder
    @AllArgsConstructor
    public static class TokenInfo {
        private Long userId;
        private String accessToken;
        private String refreshToken;
        private boolean isNewUser;
    }
}
