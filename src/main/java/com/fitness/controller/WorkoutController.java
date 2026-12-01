package com.fitness.controller;

import com.fitness.dto.common.PageResponseDto;
import com.fitness.dto.media.MediaRequestDto;
import com.fitness.dto.media.MediaResponseDto;
import com.fitness.dto.workout.WorkoutFilterDto;
import com.fitness.dto.workout.WorkoutRequestDto;
import com.fitness.dto.workout.WorkoutResponseDto;
import com.fitness.security.CustomUserDetails;
import com.fitness.service.WorkoutService;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/workouts")
@AllArgsConstructor
@Tag(name = "Workouts", description = "Управление тренировками пользователя")
@SecurityRequirement(name = "bearerAuth")
public class WorkoutController {

    private final WorkoutService workoutService;


    @Operation(
            summary = "Получить список тренировок",
            description = "Возвращает список тренировок пользователя с поддержкой фильтрации, " +
                    "сортировки и пагинации"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список тренировок успешно получен",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PageResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Ошибка в параметрах запроса",
                    content = @Content(schema = @Schema(implementation = com.fitness.dto.common.ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Не авторизован",
                    content = @Content(schema = @Schema(implementation = com.fitness.dto.common.ErrorResponse.class))
            )
    })
    @GetMapping
    public ResponseEntity<PageResponseDto<WorkoutResponseDto>> getUserWorkouts(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Параметры фильтрации и пагинации")
            @Valid WorkoutFilterDto filter) {

        PageResponseDto<WorkoutResponseDto> response =
                workoutService.getUserWorkouts(userDetails.user().getId(), filter);

        return ResponseEntity.ok(response);
    }


    @Operation(
            summary = "Получить тренировку по ID",
            description = "Возвращает детальную информацию о конкретной тренировке"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Тренировка найдена",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = WorkoutResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Не авторизован"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Тренировка не найдена",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = com.fitness.dto.common.ErrorResponse.class))
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<WorkoutResponseDto> getWorkoutById(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "ID тренировки", required = true, example = "1")
            @PathVariable Long id) {

        WorkoutResponseDto response = workoutService.getWorkoutById(userDetails.user().getId(), id);
        return ResponseEntity.ok(response);
    }


    @Operation(
            summary = "Создать новую тренировку",
            description = "Добавляет новую тренировку в историю пользователя"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Тренировка успешно создана",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = WorkoutResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Ошибка валидации данных",
                    content = @Content(schema = @Schema(implementation = com.fitness.dto.common.ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Не авторизован"
            )
    })
    @PostMapping
    public ResponseEntity<WorkoutResponseDto> createWorkout(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Данные новой тренировки", required = true)
            @Valid @RequestBody WorkoutRequestDto dto) {

        WorkoutResponseDto response = workoutService.createWorkout(userDetails.user().getId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @Operation(
            summary = "Обновить тренировку",
            description = "Обновляет данные существующей тренировки"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Тренировка обновлена"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "401", description = "Не авторизован"),
            @ApiResponse(responseCode = "404", description = "Тренировка не найдена")
    })
    @PutMapping("/{id}")
    public ResponseEntity<WorkoutResponseDto> updateWorkout(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "ID тренировки", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody WorkoutRequestDto dto) {

        WorkoutResponseDto response = workoutService.updateWorkout(userDetails.user().getId(), id, dto);
        return ResponseEntity.ok(response);
    }


    @Operation(
            summary = "Удалить тренировку",
            description = "Удаляет тренировку из истории пользователя"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Тренировка удалена"),
            @ApiResponse(responseCode = "401", description = "Не авторизован"),
            @ApiResponse(responseCode = "404", description = "Тренировка не найдена")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkout(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "ID тренировки", required = true, example = "1")
            @PathVariable Long id) {

        workoutService.deleteWorkout(userDetails.user().getId(), id);
        return ResponseEntity.noContent().build();
    }


    @Operation(
            summary = "Загрузить фото прогресса",
            description = "Загружает фотографию прогресса для указанной тренировки. Файл хранится в базе данных в формате BYTEA."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Файл успешно загружен",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = MediaResponseDto.class))
            ),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "401", description = "Не авторизован"),
            @ApiResponse(responseCode = "404", description = "Тренировка не найдена")
    })
    @PostMapping(value = "/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MediaResponseDto> uploadMedia(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Данные для загрузки файла", required = true)
            @Valid @ModelAttribute MediaRequestDto dto) {

        MediaResponseDto response = workoutService.uploadMedia(userDetails.user().getId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
