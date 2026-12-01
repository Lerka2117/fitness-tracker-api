package com.fitness.dto.media;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@Schema(description = "Запрос на загрузку файла прогресса")
public class MediaRequestDto {

    @NotNull(message = "Workout ID is required")
    @Schema(description = "ID тренировки, к которой привязывается файл", example = "1")
    private Long workoutId;

    @NotNull(message = "File is required")
    @Schema(description = "Файл для загрузки (изображение)", type = "string", format = "binary")
    private MultipartFile file;
}
