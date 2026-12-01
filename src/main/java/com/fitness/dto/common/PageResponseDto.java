package com.fitness.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
@Schema(description = "Ответ с пагинацией", example = """
        {
            "content": [
                {
                    "id": 1,
                    "title": "Morning Run",
                    "type": "CARDIO",
                    "date": "2026-03-10",
                    "durationMinutes": 30,
                    "caloriesBurned": 300,
                    "notes": "Felt good"
                }
            ],
            "page": 0,
            "size": 10,
            "totalElements": 1,
            "totalPages": 1,
            "last": true,
            "first": true
        }
        """)
public class PageResponseDto<T> {

    @Schema(description = "Список элементов на текущей странице")
    private List<T> content;

    @Schema(description = "Номер текущей страницы", example = "0")
    private int page;

    @Schema(description = "Размер страницы", example = "10")
    private int size;

    @Schema(description = "Общее количество элементов", example = "42")
    private long totalElements;

    @Schema(description = "Общее количество страниц", example = "5")
    private int totalPages;

    @Schema(description = "Является ли текущая страница последней", example = "false")
    private boolean last;

    @Schema(description = "Является ли текущая страница первой", example = "true")
    private boolean first;

}
