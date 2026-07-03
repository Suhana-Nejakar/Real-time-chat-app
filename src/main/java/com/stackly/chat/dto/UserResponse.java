package com.stackly.chat.dto;

import com.stackly.chat.entity.PresenceStatus;
import com.stackly.chat.entity.User;
import java.time.Instant;

public record UserResponse(
    Long id,
    String name,
    String email,
    PresenceStatus presenceStatus,
    Instant createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getPresenceStatus(),
            user.getCreatedAt()
        );
    }
}
