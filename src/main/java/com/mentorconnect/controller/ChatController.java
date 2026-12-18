package com.mentorconnect.controller;

import com.mentorconnect.dto.ChatMessageDto;
import com.mentorconnect.entity.ChatMessage;
import com.mentorconnect.repository.ChatMessageRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
public class ChatController {

    private final ChatMessageRepository chatRepository;

    public ChatController(ChatMessageRepository chatRepository) {
        this.chatRepository = chatRepository;
    }

    @MessageMapping("/session/{sessionId}/chat")
    @SendTo("/topic/session/{sessionId}/chat")
    public ChatMessageDto sendChat(
            @DestinationVariable String sessionId,
            ChatMessageDto dto,
            Principal principal) {

        String sender = principal != null ? principal.getName() : dto.getSenderEmail();
        String time = dto.getSentAt() != null && !dto.getSentAt().isBlank()
                ? dto.getSentAt()
                : LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));

        ChatMessage entity = new ChatMessage();
        entity.setSessionId(sessionId);
        entity.setSenderEmail(sender != null ? sender : "user");
        entity.setMessage(dto.getMessage());
        entity.setSentAt(time);
        chatRepository.save(entity);

        dto.setSessionId(sessionId);
        dto.setSenderEmail(entity.getSenderEmail());
        dto.setSentAt(time);
        return dto;
    }

    @GetMapping("/api/sessions/{sessionId}/chat")
    public ResponseEntity<List<ChatMessage>> getChatHistory(@PathVariable String sessionId) {
        return ResponseEntity.ok(chatRepository.findBySessionIdOrderByCreatedAtAsc(sessionId));
    }
}