package com.fitness.dto.workout;

import com.fitness.entity.WorkoutType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Data
@Schema(description = "Параметры фильтрации и пагинации для списка тренировок")
public class WorkoutFilterDto {

    @Schema(description = "Тип тренировки для фильтрации", example = "CARDIO")
    private WorkoutType type;

    @Schema(description = "Начальная дата диапазона", example = "2026-03-01")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateFrom;

    @Schema(description = "Конечная дата диапазона", example = "2026-03-31")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateTo;

    @Schema(description = "Минимальная длительность в минутах", example = "20")
    private Integer minDuration;

    @Schema(description = "Максимальная длительность в минутах", example = "60")
    private Integer maxDuration;

    @Schema(description = "Поле для сортировки (date или calories)", example = "date")
    private String sortBy = "date";

    @Schema(description = "Направление сортировки (asc или desc)", example = "desc")
    private String sortDir = "desc";

    @Schema(description = "Номер страницы (начиная с 0)", example = "0")
    private int page = 0;

    @Schema(description = "Размер страницы", example = "10")
    private int size = 10;
}
