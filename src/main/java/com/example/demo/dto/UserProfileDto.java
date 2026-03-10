package com.example.demo.dto;

import java.util.List;

public record UserProfileDto(
    Integer id,
    String email,
    String displayName,
    String avatarUrl,
    String budgetTierCode,
    List<String> cuisinePreferences,
    List<String> dietPreferences,
    List<String> allergies
) {}
