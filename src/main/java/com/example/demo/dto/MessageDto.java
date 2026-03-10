package com.example.demo.dto;

import java.time.LocalDateTime;

public record MessageDto(
    Integer id,
    Integer groupId,
    Integer senderId,
    String senderDisplayName,
    String senderAvatarUrl,
    String content,
    LocalDateTime createdAt
) {}
