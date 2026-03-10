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
        if (apiKey == null || apiKey.isBlank() || apiKey.contains("REPLACE_WITH_YOUR")) {
            return "Gemini API Key not configured. Please add your key to application.properties.";
        }

        System.out.println("[AI] Calling Gemini with model: " + modelName);
        WebClient client = webClientBuilder.baseUrl(baseUrl).build();

        Map<String, Object> body = Map.of(
            "contents", List.of(
                Map.of("parts", List.of(Map.of("text", message)))
            )
        );

        try {
            Map response = client.post()
                    .uri(uriBuilder -> uriBuilder
                        .path("/models/" + modelName + ":generateContent")
                        .queryParam("key", apiKey)
                        .build())
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null || !response.containsKey("candidates")) {
                return "Gemini returned an empty response. Check your API key or quota.";
            }

            List candidates = (List) response.get("candidates");
            if (candidates == null || candidates.isEmpty()) return "Gemini: No candidates found.";
            
            Map firstCandidate = (Map) candidates.get(0);
            Map content = (Map) firstCandidate.get("content");
            List parts = (List) content.get("parts");
            Map firstPart = (Map) parts.get(0);
            String reply = (String) firstPart.get("text");
            
            System.out.println("[AI] Gemini responded successfully.");
            return reply;
        } catch (Exception e) {
            System.err.println("[AI] Error calling Gemini: " + e.getMessage());
            return "Error calling Gemini: " + e.getMessage();
        }
    }
}
