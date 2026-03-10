package com.example.demo.websocket;

import com.example.demo.dto.MessageDto;
import com.example.demo.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class GroupChatWebSocketController {

    private final GroupService groupService;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Mobile app sends to: /app/group/{id}/send
     * Backend broadcasts to: /topic/group/{id}
     */
    @MessageMapping("/group/{id}/send")
    public void handleMessage(@DestinationVariable Integer id,
                              @Payload String content,
                              Principal principal) {
        // 1. Save to DB
        MessageDto savedMsg = groupService.sendMessage(principal.getName(), id, content);

        // 2. Broadcast to all subscribers of this group
        messagingTemplate.convertAndSend("/topic/group/" + id, savedMsg);
    }
}
