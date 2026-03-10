package com.example.demo.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OpenAiClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${ai.openai.api-key}")
    private String apiKey;

    @Value("${ai.openai.base-url}")
    private String baseUrl;

    @Value("${ai.openai.model}")
    private String modelName;

    public String chat(String message) {
        if (apiKey == null || apiKey.isBlank()) return "OpenAI API Key not configured.";

        WebClient client = webClientBuilder.baseUrl(baseUrl).build();

        Map<String, Object> body = Map.of(
            "model", modelName,
            "messages", List.of(
                Map.of("role", "system", "content", "You are MealCraft Assistant, a culinary expert."),
                Map.of("role", "user", "content", message)
            )
        );

        try {
            Map response = client.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            List choices = (List) response.get("choices");
            Map firstChoice = (Map) choices.get(0);
            Map msg = (Map) firstChoice.get("message");
            return (String) msg.get("content");
        } catch (Exception e) {
            return "Error calling OpenAI: " + e.getMessage();
        }
    }
}
