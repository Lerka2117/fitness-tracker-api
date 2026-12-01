package com.fitness.controller;

import com.fitness.dto.auth.UserCredentialsDto;
import com.fitness.dto.auth.UserRegistrationDto;
import com.fitness.dto.auth.AccessTokenDto;
import com.fitness.dto.auth.JwtAuthenticationDto;
import com.fitness.dto.auth.RefreshTokenDto;
import com.fitness.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@Tag(name = "Authentication", description = "Управление аутентификацией и регистрацией пользователей")
public class AuthController {

    private final AuthService authService;


    @Operation(
            summary = "Регистрация нового пользователя",
            description = "Создает нового пользователя и автоматически возвращает JWT токены для входа"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Пользователь успешно зарегистрирован",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = JwtAuthenticationDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Ошибка валидации данных",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = com.fitness.dto.common.ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Пользователь с таким email уже существует",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = com.fitness.dto.common.ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = com.fitness.dto.common.ErrorResponse.class))
            )
    })
    @PostMapping("/registration")
    public ResponseEntity<JwtAuthenticationDto> registerUser(
            @Valid @RequestBody
            @Parameter(description = "Данные для регистрации", required = true)
            UserRegistrationDto registrationDTO) {

        JwtAuthenticationDto authResponse = authService.userRegistration(registrationDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authResponse);
    }


    @Operation(
            summary = "Вход в систему",
            description = "Аутентификация пользователя по email и паролю. Возвращает JWT токены."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Успешный вход",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = JwtAuthenticationDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Ошибка валидации",
                    content = @Content(schema = @Schema(implementation = com.fitness.dto.common.ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Неверный email или пароль",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = com.fitness.dto.common.ErrorResponse.class))
            )
    })
    @PostMapping("/sign-in")
    public ResponseEntity<JwtAuthenticationDto> singIn(
            @Valid @RequestBody
            @Parameter(description = "Учетные данные пользователя", required = true)
            UserCredentialsDto userCredentialsDto) {

        JwtAuthenticationDto jwtAuthenticationDto = authService.singIn(userCredentialsDto);
        return ResponseEntity.ok(jwtAuthenticationDto);
    }


    @Operation(
            summary = "Обновление access токена",
            description = "Получение нового access токена с использованием refresh токена"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Новый access токен успешно создан",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AccessTokenDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Refresh token не предоставлен",
                    content = @Content(schema = @Schema(implementation = com.fitness.dto.common.ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Refresh token недействителен, истек или отозван",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = com.fitness.dto.common.ErrorResponse.class))
            )
    })
    @PostMapping("/refresh")
    public AccessTokenDto refresh(
            @Valid @RequestBody
            @Parameter(description = "Refresh токен", required = true)
            RefreshTokenDto refreshTokenDto) {

        return authService.refreshToken(refreshTokenDto);
    }


    @Operation(
            summary = "Выход из системы",
            description = "Деактивирует все refresh токены пользователя",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Успешный выход (нет содержимого)"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Токен недействителен или истек",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = com.fitness.dto.common.ErrorResponse.class))
            )
    })
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader("Authorization")
            @Parameter(description = "JWT токен в формате 'Bearer {token}'",
                    required = true, example = "Bearer eyJhbGciOiJIUzI1NiIs...")
            String token) {

        authService.logout(token.substring(7));
        return ResponseEntity.noContent().build();
    }
}
