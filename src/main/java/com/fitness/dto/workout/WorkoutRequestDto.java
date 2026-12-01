package com.fitness.dto.workout;

import com.fitness.entity.WorkoutType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Schema(description = "Запрос на создание или обновление тренировки", example = """
        {
            "title": "Morning Run",
            "type": "CARDIO",
            "date": "2026-03-10",
            "durationMinutes": 30,
            "caloriesBurned": 300,
            "notes": "Felt good, new personal record"
        }
        """)
public class WorkoutRequestDto {

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must be ≤ 100 characters")
    @Schema(description = "Название тренировки")
    private String title;

    @NotNull(message = "Workout type is required")
    @Schema(description = "Тип тренировки")
    private WorkoutType type;

    @NotNull(message = "Date is required")
    @PastOrPresent(message = "Date must not be in the future")
    @Schema(description = "Дата тренировки")
    private LocalDate date;

    @NotNull(message = "Duration is required")
    @Positive(message = "Duration must be > 0")
    @Schema(description = "Длительность в минутах")
    private Integer durationMinutes;

    @Positive(message = "Calories must be > 0")
    @Schema(description = "Сожженные калории")
    private Integer caloriesBurned;

    @Schema(description = "Дополнительные заметки")
    private String notes;
}
