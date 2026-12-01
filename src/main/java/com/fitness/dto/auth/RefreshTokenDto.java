package com.fitness.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Запрос на обновление access токена", example = """
        {
            "refreshToken": "550e8400-e29b-41d4-a716-446655440000"
        }
        """)
public class RefreshTokenDto {

    @NotBlank(message = "Refresh token is required")
    @Schema(description = "Refresh токен")
    private String refreshToken;
}
