package com.fitness.dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.time.Instant;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Стандартный ответ с ошибкой", example = """
        {
            "message": "User with email john@mail.com already exists",
            "code": "USER_ALREADY_EXISTS",
            "status": 409,
            "timestamp": "2024-03-12T10:30:45.123Z",
            "path": "/auth/registration",
            "errors": {
                "email": "Email already in use",
                "username": "Username too short"
            }
        }
        """)
public class ErrorResponse {

    @Schema(description = "Сообщение об ошибке")
    private String message;

    @Schema(description = "Код ошибки")
    private String code;

    @Schema(description = "HTTP статус")
    private int status;

    @Schema(description = "Время возникновения ошибки")
    private Instant timestamp;

    @Schema(description = "URL запроса")
    private String path;

    @Schema(description = "Детальные ошибки валидации (для 400 статуса)")
    private Map<String, String> errors;

    public static ErrorResponse of(String message, String code, int status, String path) {
        return ErrorResponse.builder()
                .message(message)
                .code(code)
                .status(status)
                .timestamp(Instant.now())
                .path(path)
                .build();
    }

    public static ErrorResponse of(String message, int status, String path) {
        return of(message, "ERROR", status, path);
    }

    public static ErrorResponse validationError(String message, Map<String, String> errors, String path) {
        return ErrorResponse.builder()
                .message(message)
                .code("VALIDATION_FAILED")
                .status(400)
                .timestamp(Instant.now())
                .path(path)
                .errors(errors)
                .build();
    }
}
