package com.example.community_api.global.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;

@Schema(description = "공통 에러 응답")
public record ErrorResponse(

        @Schema(
                description = "HTTP 상태 코드",
                example = "400"
        )
        int status,

        @Schema(
                description = "에러 코드",
                example = "INVALID_INPUT"
        )
        String code,

        @Schema(
                description = "에러 메시지",
                example = "요청 값이 올바르지 않습니다."
        )
        String message,

        @Schema(
                description = "필드별 유효성 검사 오류. 오류가 없으면 빈 객체를 반환합니다.",
                example = "{\"email\":\"올바른 이메일 형식이어야 합니다.\"}"
        )
        Map<String, String> errors,

        @Schema(
                description = "에러 발생 시각",
                type = "string",
                format = "date-time",
                example = "2026-12-20T09:00:00Z"
        )
        Instant timestamp

) {

    public static ErrorResponse of(ErrorCode errorCode) {
        return new ErrorResponse(
                errorCode.getStatus().value(),
                errorCode.getCode(),
                errorCode.getMessage(),
                Map.of(),
                Instant.now()
        );
    }

    public static ErrorResponse of(
            ErrorCode errorCode,
            Map<String, String> errors
    ) {
        return new ErrorResponse(
                errorCode.getStatus().value(),
                errorCode.getCode(),
                errorCode.getMessage(),
                errors,
                Instant.now()
        );
    }
}
