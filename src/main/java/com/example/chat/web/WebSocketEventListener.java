package com.example.chat.web;

import com.example.chat.model.ChatMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.time.Instant;
import java.util.Map;

@Slf4j
@Component
public class WebSocketEventListener {

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketEventListener(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Map<String, Object> session = accessor.getSessionAttributes();
        if (session == null) {
            return;
        }

        Object usernameObj = session.get("username");
        Object roomObj = session.get("room");

        if (!(usernameObj instanceof String username) || username.isBlank()) {
            return;
        }
        if (!(roomObj instanceof String room) || room.isBlank()) {
            roomObj = "general";
        }

        ChatMessage left = new ChatMessage();
        left.setType(ChatMessage.MessageType.LEAVE);
        left.setSender(username);
        left.setRoom(roomObj.toString());
        left.setContent("left the room");
        left.setTimestamp(Instant.now());

        messagingTemplate.convertAndSend("/topic/rooms/" + roomObj, left);
        log.info("disconnect room={} sender={}", roomObj, username);
    }
}
