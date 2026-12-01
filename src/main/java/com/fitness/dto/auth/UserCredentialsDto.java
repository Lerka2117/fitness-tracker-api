package com.fitness.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Учетные данные для входа", example = """
        {
            "email": "john.doe@example.com",
            "password": "securePassword123"
        }
        """)
public class UserCredentialsDto {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Schema(description = "Email пользователя")
    private String email;

    @NotBlank(message = "Password is required")
    @Schema(description = "Пароль")
    private String password;
}
