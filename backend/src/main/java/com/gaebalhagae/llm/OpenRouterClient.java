package com.gaebalhagae.llm;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * OpenRouter (OpenAI 호환). AI 상담의 세 번째 모델. 무료 모델은 하루 50회라 시연 전 연습을 줄일 것 (결정 2)
 * 무료 모델이 자주 내려가서, 모델을 여러 개 받아 OpenRouter 의 models 배열로 보냅니다.
 * 앞 모델이 오류(404·429 등)면 OpenRouter 가 다음 모델로 넘기고, 맨 끝은 무료 모델 자동 선택(openrouter/free)입니다.
 */
@Slf4j
@Component
public class OpenRouterClient implements LlmClient {

    /** 무료 모델 중 하나를 OpenRouter 가 골라 주는 라우터. 목록 맨 끝의 마지막 대비책 */
    static final String FREE_ROUTER = "openrouter/free";

    /** 상담 JSON 한 건에 충분한 출력 토큰 상한 */
    static final int MAX_TOKENS = 1500;

    private final RestClient restClient;
    private final List<String> models;

    public OpenRouterClient(RestClient.Builder builder,
                            @Value("${llm.openrouter.base-url}") String baseUrl,
                            @Value("${llm.openrouter.api-key}") String apiKey,
                            @Value("${llm.openrouter.model}") String model) {
        this.restClient = builder.clone()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("X-Title", "kungkung")
                .build();
        this.models = parseModels(model);
    }

    /** "a:free, b:free" → [a:free, b:free, openrouter/free] (빈 값·중복 제거) */
    static List<String> parseModels(String raw) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        Arrays.stream(raw == null ? new String[0] : raw.split(","))
                .map(String::strip)
                .filter(s -> !s.isEmpty())
                .forEach(set::add);
        set.add(FREE_ROUTER);
        return List.copyOf(set);
    }

    /** model 은 첫 번째, models 는 대체 순서 전체 */
    static Map<String, Object> requestBody(List<String> models, String system, String user) {
        return Map.of(
                "model", models.get(0),
                "models", new ArrayList<>(models),
                "messages", List.of(
                        Map.of("role", "system", "content", system),
                        Map.of("role", "user", "content", user)),
                "response_format", Map.of("type", "json_object"),
                "temperature", 0.2,
                "max_tokens", MAX_TOKENS);   // 답변 길이 상한: 무료 모델이 길게 써서 시간 초과 나는 것 방지
    }

    @Override
    public String completeJson(String system, String user) {
        JsonNode res = restClient.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody(models, system, user))
                .retrieve()
                .body(JsonNode.class);
        String used = res.path("model").asText("");
        if (!used.isEmpty() && !used.equals(models.get(0))) {
            log.info("OpenRouter 대체 모델로 답변 primary={} used={}", models.get(0), used);
        }
        return res.path("choices").path(0).path("message").path("content").asText();
    }

    @Override
    public String name() {
        return "openrouter/" + models.get(0);
    }
}
