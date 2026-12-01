package com.fitness.dto.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AiChatRequest {
    @NotBlank(message = "Сообщение не должно быть пустым")
    @Size(max = 2000, message = "Сообщение не должно превышать 2000 символов")
    private String message;

    @Size(max = 100)
    private String goal;

    @Size(max = 100)
    private String experienceLevel;

    @Size(max = 500)
    private String equipment;

    @Size(max = 500)
    private String injuries;
}
