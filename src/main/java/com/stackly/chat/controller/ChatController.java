package com.stackly.chat.controller;

import com.stackly.chat.dto.ChatDtos.GroupMessageRequest;
import com.stackly.chat.dto.ChatDtos.MessageResponse;
import com.stackly.chat.dto.ChatDtos.PrivateMessageRequest;
import com.stackly.chat.entity.User;
import com.stackly.chat.service.ChatService;
import com.stackly.chat.service.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final CurrentUserService currentUserService;

    public ChatController(ChatService chatService, CurrentUserService currentUserService) {
        this.chatService = chatService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/history/{userId}")
    public Page<MessageResponse> privateHistory(
        @PathVariable Long userId,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        return chatService.privateHistory(currentUserService.currentUser(), userId, pageable);
    }

    @PostMapping("/send")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse sendPrivate(@Valid @RequestBody PrivateMessageRequest request) {
        User sender = currentUserService.currentUser();
        return chatService.sendPrivateMessage(sender, request.receiverId(), request.content());
    }

    @PostMapping("/groups/send")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse sendGroup(@Valid @RequestBody GroupMessageRequest request) {
        User sender = currentUserService.currentUser();
        return chatService.sendGroupMessage(sender, request.groupId(), request.content());
    }
}
