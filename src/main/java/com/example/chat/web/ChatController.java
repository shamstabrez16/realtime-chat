package com.example.chat.web;

import com.example.chat.model.ChatMessage;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.util.Map;

@Controller
@Slf4j
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.send")
    @SendTo("/topic/public")
    public void sendMessage(@Valid @Payload ChatMessage message) {
        ChatMessage out = new ChatMessage();
        out.setType(ChatMessage.MessageType.CHAT);
        out.setSender(message.getSender());
        out.setRoom(normalizeRoom(message.getRoom()));
        out.setContent(message.getContent());
        out.setTimestamp(Instant.now());

        log.info("room={} sender={} content={}", out.getRoom(), out.getSender(), out.getContent());
        messagingTemplate.convertAndSend(roomTopic(out.getRoom()), out);
    }

    @MessageMapping("/chat.join")
    public void join(
            @Valid @Payload ChatMessage message,
            SimpMessageHeaderAccessor headerAccessor
    ) {
        Map<String, Object> session = headerAccessor.getSessionAttributes();
        if (session != null) {
            session.put("username", message.getSender());
            session.put("room", normalizeRoom(message.getRoom()));
        }

        ChatMessage joined = new ChatMessage();
        joined.setType(ChatMessage.MessageType.JOIN);
        joined.setSender(message.getSender());
        joined.setRoom(normalizeRoom(message.getRoom()));
        joined.setContent("joined the room");
        joined.setTimestamp(Instant.now());

        log.info("room={} join sender={}", joined.getRoom(), joined.getSender());
        messagingTemplate.convertAndSend(roomTopic(joined.getRoom()), joined);
    }

    @MessageMapping("/chat.leave")
    public void leave(@Valid @Payload ChatMessage message) {
        ChatMessage left = new ChatMessage();
        left.setType(ChatMessage.MessageType.LEAVE);
        left.setSender(message.getSender());
        left.setRoom(normalizeRoom(message.getRoom()));
        left.setContent("left the room");
        left.setTimestamp(Instant.now());

        log.info("room={} leave sender={}", left.getRoom(), left.getSender());
        messagingTemplate.convertAndSend(roomTopic(left.getRoom()), left);
    }

    private static String roomTopic(String normalizedRoom) {
        return "/topic/rooms/" + normalizedRoom;
    }

    private static String normalizeRoom(String room) {
        if (room == null) {
            return "general";
        }
        String trimmed = room.trim().toLowerCase();
        if (trimmed.isBlank()) {
            return "general";
        }
        // Why: keep destinations safe + consistent between UI and server.
        return trimmed.replaceAll("[^a-z0-9_-]", "-");
    }

}
