package com.stackly.chat.dto;

import com.stackly.chat.entity.ChatGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class GroupDtos {

    private GroupDtos() {
    }

    public record CreateGroupRequest(
        @NotBlank @Size(max = 120) String name
    ) {
    }

    public record AddMemberRequest(
        @NotNull Long userId
    ) {
    }

    public record GroupResponse(
        Long id,
        String name,
        Long createdBy,
        Instant createdAt
    ) {
        public static GroupResponse from(ChatGroup group) {
            return new GroupResponse(
                group.getId(),
                group.getName(),
                group.getCreatedBy().getId(),
                group.getCreatedAt()
            );
        }
    }
}
