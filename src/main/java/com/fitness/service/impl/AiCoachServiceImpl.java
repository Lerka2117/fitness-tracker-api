package com.fitness.service.impl;

import com.fitness.dto.ai.AiChatRequest;
import com.fitness.service.AiCoachService;
import lombok.RequiredArgsConstructor;
import com.fitness.config.AiProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiCoachServiceImpl implements AiCoachService {
    private final AiProperties properties;

    private final RestClient.Builder restClientBuilder;




    @Override
    public String reply(AiChatRequest request) {
        String profile = profile(request);
        String system = "Ты — виртуальный фитнес-тренер FitTrack. Отвечай по-русски, дружелюбно и конкретно. " +
                "Учитывай цель, опыт, доступный инвентарь и указанные травмы. При травмах, боли или хронических " +
                "заболеваниях не ставь диагноз и не назначай лечение; предложи прекратить болезненное упражнение " +
                "и обратиться к врачу. Не обещай медицинских результатов. Для техники описывай безопасные базовые " +
                "ориентиры. Профиль пользователя: " + profile;
        return complete(system, request.getMessage());
    }

    @Override
    public String createPlan(AiChatRequest request) {
        String system = "Ты — виртуальный фитнес-тренер FitTrack. Составь практичную программу на 7 дней по-русски. " +
                "Учитывай цель, опыт, инвентарь и травмы. Для каждого тренировочного дня укажи упражнения, подходы, " +
                "повторения или длительность, отдых и разминку. Добавь дни восстановления и короткие рекомендации " +
                "по постепенному увеличению нагрузки. Не ставь диагнозы и не предписывай лечение. Если сообщена " +
                "травма, избегай нагрузки на эту область и посоветуй согласовать план с врачом. Профиль: " + profile(request);
        return complete(system, "Составь план тренировок на неделю. Дополнительные пожелания: " + safe(request.getMessage()));
    }

    private String complete(String system, String userMessage) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "AI-тренер не настроен: задайте переменную окружения AI_API_KEY");
        }
        try {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(10_000);
            factory.setReadTimeout(90_000);
            Map<?, ?> response = restClientBuilder.clone().baseUrl(properties.getBaseUrl())
                    .requestFactory(factory).build()
                    .post().uri("/chat/completions")
                    .header("Authorization", "Bearer " + properties.getApiKey())
                    .body(Map.of("model", properties.getModel(), "messages", List.of(
                            Map.of("role", "system", "content", system),
                            Map.of("role", "user", "content", userMessage))))
                    .retrieve().body(Map.class);
            if (response == null || !(response.get("choices") instanceof List<?> choices) || choices.isEmpty()) {
                throw new IllegalStateException("Пустой ответ AI-сервиса");
            }
            if (!(choices.get(0) instanceof Map<?, ?> choice)) {
                throw new IllegalStateException("Некорректный ответ AI-сервиса");
            }
            Object message = choice.get("message");
            Object content = message instanceof Map<?, ?> map ? map.get("content") : null;
            if (!(content instanceof String answer) || answer.isBlank()) {
                throw new IllegalStateException("AI-сервис не вернул текст ответа");
            }
            return answer;
        } catch (RestClientResponseException exception) {
            String reason = switch (exception.getStatusCode().value()) {
                case 401, 403 -> "ИИ-провайдер отклонил доступ. Проверьте серверный AI_API_KEY и доступ к модели.";
                case 404 -> "Модель или адрес ИИ-сервиса не найдены. Проверьте AI_MODEL и AI_BASE_URL.";
                case 429 -> "Достигнут лимит ИИ-провайдера. Проверьте квоту и баланс API или повторите позже.";
                default -> "ИИ-провайдер временно недоступен (HTTP " + exception.getStatusCode().value() + "). Повторите позже.";
            };
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, reason);
        } catch (ResourceAccessException exception) {
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT,
                    "Нет ответа от ИИ-провайдера. Проверьте подключение сервера к сети и AI_BASE_URL.");
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Не удалось получить ответ AI-тренера. Попробуйте позже.");
        }
    }

    private String profile(AiChatRequest request) {
        return "цель=" + safe(request.getGoal()) + "; уровень=" + safe(request.getExperienceLevel()) +
                "; инвентарь=" + safe(request.getEquipment()) + "; травмы=" + safe(request.getInjuries());
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "не указано" : value.trim();
    }
}
