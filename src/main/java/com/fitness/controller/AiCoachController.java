package com.fitness.controller;

import com.fitness.dto.ai.AiChatRequest;
import com.fitness.dto.ai.AiChatResponse;
import com.fitness.service.AiCoachService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiCoachController {
    private final AiCoachService aiCoachService;

    @PostMapping("/chat")
    public AiChatResponse chat(@Valid @RequestBody AiChatRequest request) {
        return new AiChatResponse(aiCoachService.reply(request));
    }

    @PostMapping("/plan")
    public AiChatResponse generatePlan(@Valid @RequestBody AiChatRequest request) {
        return new AiChatResponse(aiCoachService.createPlan(request));
    }
}
