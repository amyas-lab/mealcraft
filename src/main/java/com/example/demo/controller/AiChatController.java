package com.example.demo.controller;

import com.example.demo.ai.AiProviderRouter;
import com.example.demo.dto.AiChatRequest;
import com.example.demo.dto.AiChatResponse;
import com.example.demo.entity.ChatMessage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai/chat")
@RequiredArgsConstructor
public class AiChatController {

    private final AiProviderRouter aiProviderRouter;

    @PostMapping
    public ResponseEntity<AiChatResponse> chat(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody AiChatRequest request) {
        return ResponseEntity.ok(aiProviderRouter.route(user.getUsername(), request));
    }

    @GetMapping("/history")
    public ResponseEntity<List<ChatMessage>> getHistory(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(aiProviderRouter.getHistory(user.getUsername()));
    }
}
