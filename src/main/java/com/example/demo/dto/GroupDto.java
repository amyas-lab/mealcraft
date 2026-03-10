package com.example.demo.dto;

import java.time.LocalDateTime;

public record GroupDto(
    Integer id,
    String name,
    String description,
    String grabLink,
    Integer createdById,
    String createdByDisplayName,
    LocalDateTime createdAt,
    int memberCount
) {}
