package com.fitness.dto.media;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Ответ с данными загруженного файла", example = """
        {
            "id": 1,
            "fileName": "progress_20260311.jpg",
            "fileType": "image/jpeg",
            "workoutId": 1,
            "uploadDate": "2024-03-12T10:30:45.123Z"
        }
        """)
public class MediaResponseDto {

    @Schema(description = "ID медиафайла")
    private Long id;

    @Schema(description = "Имя файла")
    private String fileName;

    @Schema(description = "MIME-тип файла")
    private String fileType;

    @Schema(description = "ID тренировки")
    private Long workoutId;

    @Schema(description = "Дата и время загрузки")
    private LocalDateTime uploadDate;

}
