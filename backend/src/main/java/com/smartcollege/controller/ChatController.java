package com.smartcollege.controller;

import com.smartcollege.entity.ChatMessage;
import com.smartcollege.entity.Section;
import com.smartcollege.repository.ChatMessageRepository;
import com.smartcollege.repository.SectionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/messages")
@CrossOrigin
public class ChatController {

    private final ChatMessageRepository repository;
    private final SectionRepository sectionRepository;

    public ChatController(ChatMessageRepository repository, SectionRepository sectionRepository) {
        this.repository = repository;
        this.sectionRepository = sectionRepository;
    }

    @GetMapping
    public ResponseEntity<List<ChatMessage>> getMessages(@RequestParam(required = false) Long sectionId) {
        if (sectionId != null) {
            return ResponseEntity.ok(repository.findBySectionIdOrderByTimestampAsc(sectionId));
        }
        return ResponseEntity.ok(repository.findAllByOrderByTimestampAsc());
    }

    @PostMapping
    public ResponseEntity<ChatMessage> sendMessageRest(@RequestBody Map<String, Object> payload) {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSenderId(String.valueOf(payload.get("senderId")));
        chatMessage.setSenderName(String.valueOf(payload.get("senderName")));
        chatMessage.setContent(String.valueOf(payload.get("content")));
        chatMessage.setTimestamp(LocalDateTime.now());

        if (payload.get("sectionId") != null) {
            try {
                Long sectionId = Long.valueOf(String.valueOf(payload.get("sectionId")));
                Section section = sectionRepository.findById(sectionId).orElse(null);
                chatMessage.setSection(section);
            } catch (Exception e) {
                // Ignore parsing errors for section
            }
        }

        ChatMessage saved = repository.save(chatMessage);
        return ResponseEntity.ok(saved);
    }

    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(@Payload ChatMessage chatMessage) {
        chatMessage.setTimestamp(LocalDateTime.now());
        return repository.save(chatMessage);
    }
}
