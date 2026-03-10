package com.example.demo.dto;

import java.time.LocalDateTime;

public record RecipeDto(
    Integer id,
    String title,
    String description,
    String ingredients,
    String instructions,
    String sourceUrl,
    String cuisineType,
    LocalDateTime createdAt
) {}
