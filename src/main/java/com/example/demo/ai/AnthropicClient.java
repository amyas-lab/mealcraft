package com.example.demo.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class AnthropicClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${ai.anthropic.api-key}")
    private String apiKey;

    @Value("${ai.anthropic.base-url}")
    private String baseUrl;

    @Value("${ai.anthropic.model}")
    private String modelName;

    public String chat(String message) {
        if (apiKey == null || apiKey.isBlank()) return "Anthropic API Key not configured.";

        WebClient client = webClientBuilder.baseUrl(baseUrl).build();

        Map<String, Object> body = Map.of(
            "model", modelName,
            "max_tokens", 1024,
            "messages", List.of(
                Map.of("role", "user", "content", message)
            )
        );

        try {
            Map response = client.post()
                    .uri("/messages")
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            List content = (List) response.get("content");
            Map firstItem = (Map) content.get(0);
            return (String) firstItem.get("text");
        } catch (Exception e) {
            return "Error calling Anthropic: " + e.getMessage();
        }
    }
}
