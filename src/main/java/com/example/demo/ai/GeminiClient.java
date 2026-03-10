package com.example.demo.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class GeminiClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${ai.gemini.api-key}")
    private String apiKey;

    @Value("${ai.gemini.base-url}")
    private String baseUrl;

    @Value("${ai.gemini.model}")
    private String modelName;

    public String chat(String message) {
        if (apiKey == null || apiKey.isBlank()) return "Gemini API Key not configured.";

        WebClient client = webClientBuilder.baseUrl(baseUrl).build();

        Map<String, Object> body = Map.of(
            "contents", List.of(
                Map.of("parts", List.of(Map.of("text", message)))
            )
        );

        try {
            // Note: Gemini usually appends ?key=API_KEY to the URL
            Map response = client.post()
                    .uri(uriBuilder -> uriBuilder
                        .path("/models/" + modelName + ":generateContent")
                        .queryParam("key", apiKey)
                        .build())
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            List candidates = (List) response.get("candidates");
            Map firstCandidate = (Map) candidates.get(0);
            Map content = (Map) firstCandidate.get("content");
            List parts = (List) content.get("parts");
            Map firstPart = (Map) parts.get(0);
            return (String) firstPart.get("text");
        } catch (Exception e) {
            return "Error calling Gemini: " + e.getMessage();
        }
    }
}
