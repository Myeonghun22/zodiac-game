package com.zodiac.game.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public class GameException extends RuntimeException {

    private final ErrorCode errorCode;

    public GameException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    @Getter
    @AllArgsConstructor
    public enum ErrorCode {
        // 인증
        INVALID_TOKEN(401, "유효하지 않은 토큰입니다"),
        EXPIRED_TOKEN(401, "만료된 토큰입니다"),
        ACCOUNT_BANNED(403, "정지된 계정입니다"),
        ACCOUNT_NOT_FOUND(404, "계정을 찾을 수 없습니다"),

        // 캐릭터
        CHARACTER_NOT_FOUND(404, "캐릭터를 찾을 수 없습니다"),
        CHARACTER_NOT_OWNED(400, "보유하지 않은 캐릭터입니다"),
        CHARACTER_MAX_LEVEL(400, "이미 최대 레벨입니다"),

        // 재화
        INSUFFICIENT_GOLD(400, "골드가 부족합니다"),
        INSUFFICIENT_GEM(400, "젬이 부족합니다"),
        INSUFFICIENT_TICKET(400, "소환권이 부족합니다"),
        INSUFFICIENT_MATERIAL(400, "재료가 부족합니다"),

        // 소환
        BANNER_NOT_FOUND(404, "배너를 찾을 수 없습니다"),
        BANNER_EXPIRED(400, "만료된 배너입니다"),

        // 스테이지
        STAGE_NOT_FOUND(404, "스테이지를 찾을 수 없습니다"),
        STAGE_NOT_CLEARED(400, "이전 스테이지를 먼저 클리어해야 합니다"),

        // 장비
        EQUIPMENT_NOT_FOUND(404, "장비를 찾을 수 없습니다"),

        // 공통
        DUPLICATE_REQUEST(429, "중복 요청입니다. 잠시 후 다시 시도해주세요"),
        INTERNAL_ERROR(500, "서버 오류가 발생했습니다");

        private final int status;
        private final String message;
    }
}
