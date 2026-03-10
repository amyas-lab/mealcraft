package com.example.demo.ai;

import com.example.demo.dto.AiChatRequest;
import com.example.demo.dto.AiChatResponse;
import com.example.demo.entity.ChatMessage;
import com.example.demo.entity.User;
import com.example.demo.repository.ChatMessageRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AiProviderRouter {

    private final OpenAiClient openAiClient;
    private final AnthropicClient anthropicClient;
    private final GeminiClient geminiClient;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    @Transactional
    public AiChatResponse route(String email, AiChatRequest req) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 1. Persist user message
        chatMessageRepository.save(
            ChatMessage.builder().user(user).role(ChatMessage.Role.user).content(req.message()).build()
        );

        // 2. Fetch history (optional: pass to models for context)
        // List<ChatMessage> history = chatMessageRepository.findByUserIdOrderByCreatedAtAsc(user.getId());

        // 3. Route to provider
        String reply = switch (req.model().toLowerCase()) {
            case "openai" -> openAiClient.chat(req.message());
            case "anthropic" -> anthropicClient.chat(req.message());
            case "gemini" -> geminiClient.chat(req.message());
            default -> throw new IllegalArgumentException("Unknown provider: " + req.model());
        };

        // 4. Persist assistant reply
        chatMessageRepository.save(
            ChatMessage.builder().user(user).role(ChatMessage.Role.assistant).content(reply).build()
        );

        return new AiChatResponse(req.model(), reply);
    }

    public List<ChatMessage> getHistory(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return chatMessageRepository.findByUserIdOrderByCreatedAtAsc(user.getId());
    }
}
