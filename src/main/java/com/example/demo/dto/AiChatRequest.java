package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * model: "openai" | "gemini" | "anthropic"
 */
public record AiChatRequest(
    @NotBlank String message,
    @Pattern(regexp = "openai|gemini|anthropic", message = "Model must be openai, gemini, or anthropic")
    String model
) {}
