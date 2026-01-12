package com.example.chat.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessage {
    private MessageType type;

    @NotBlank
    private String sender;

    private String room;

    private String content;

    private Instant timestamp;

    public enum MessageType {
        JOIN,
        CHAT,
        LEAVE
    }


}
