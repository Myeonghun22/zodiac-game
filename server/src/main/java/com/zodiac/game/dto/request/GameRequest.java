package com.zodiac.game.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class GameRequest {

    @Getter
    @NoArgsConstructor
    public static class GachaPull {
        @NotNull(message = "배너 ID는 필수입니다")
        private Long bannerId;

        @NotBlank(message = "소환 타입은 필수입니다")
        private String pullType;      // SINGLE, TEN
    }

    @Getter
    @NoArgsConstructor
    public static class BattleStart {
        @NotNull(message = "스테이지 ID는 필수입니다")
        private Long stageId;
    }

    @Getter
    @NoArgsConstructor
    public static class EquipRequest {
        @NotNull(message = "캐릭터 ID는 필수입니다")
        private Long userCharacterId;
    }

    @Getter
    @NoArgsConstructor
    public static class EnhanceRequest {
        @NotNull @Min(1)
        private Integer levelCount;
    }
}
