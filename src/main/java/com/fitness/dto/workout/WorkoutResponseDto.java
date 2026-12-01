package com.fitness.dto.workout;

import com.fitness.entity.WorkoutType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;

@Data
@Schema(description = "Ответ с данными тренировки", example = """
        {
            "id": 1,
            "title": "Morning Run",
            "type": "CARDIO",
            "date": "2026-03-10",
            "durationMinutes": 30,
            "caloriesBurned": 300,
            "notes": "Felt good"
        }
        """)
public class WorkoutResponseDto {

    @Schema(description = "ID тренировки")
    private Long id;

    @Schema(description = "Название тренировки")
    private String title;

    @Schema(description = "Тип тренировки")
    private WorkoutType type;

    @Schema(description = "Дата тренировки")
    private LocalDate date;

    @Schema(description = "Длительность в минутах")
    private Integer durationMinutes;

    @Schema(description = "Сожженные калории")
    private Integer caloriesBurned;

    @Schema(description = "Заметки")
    private String notes;

}