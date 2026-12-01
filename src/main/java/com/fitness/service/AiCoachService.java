package com.fitness.service;

import com.fitness.dto.ai.AiChatRequest;

public interface AiCoachService {
    String reply(AiChatRequest request);
    String createPlan(AiChatRequest request);
}
