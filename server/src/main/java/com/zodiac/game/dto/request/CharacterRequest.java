package com.zodiac.game.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class CharacterRequest {

    @Getter
    @NoArgsConstructor
    public static class LevelUp {
        @NotNull(message = "레벨업 횟수는 필수입니다")
        @Min(value = 1, message = "최소 1회 이상이어야 합니다")
        private Integer levelCount;
    }
}
