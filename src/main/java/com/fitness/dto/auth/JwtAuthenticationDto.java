package com.fitness.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Ответ с токенами аутентификации", example = """
        {
            "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJqb2huQGV4YW1wbGUuY29tIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c",
            "refreshToken": "550e8400-e29b-41d4-a716-446655440000"
        }
        """)
public class JwtAuthenticationDto {

    @Schema(description = "JWT access токен")
    private String token;

    @Schema(description = "Refresh токен для обновления access токена")
    private String refreshToken;

}
