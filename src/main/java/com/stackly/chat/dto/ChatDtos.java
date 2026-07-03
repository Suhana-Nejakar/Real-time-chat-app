package com.stackly.chat.dto;

import com.stackly.chat.entity.Message;
import com.stackly.chat.entity.MessageStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class ChatDtos {

    private ChatDtos() {
    }

    public record PrivateMessageRequest(
        @NotNull Long receiverId,
        @NotBlank @Size(max = 4000) String content
    ) {
    }

    public record GroupMessageRequest(
        @NotNull Long groupId,
        @NotBlank @Size(max = 4000) String content
    ) {
    }

    public record MessageResponse(
        Long id,
        Long senderId,
        String senderName,
        Long receiverId,
        Long groupId,
        String content,
        MessageStatus status,
        Instant createdAt
    ) {
        public static MessageResponse from(Message message) {
            return new MessageResponse(
                message.getId(),
                message.getSender().getId(),
                message.getSender().getName(),
                message.getReceiver() == null ? null : message.getReceiver().getId(),
                message.getGroup() == null ? null : message.getGroup().getId(),
                message.getContent(),
                message.getStatus(),
                message.getCreatedAt()
            );
        }
    }
}
