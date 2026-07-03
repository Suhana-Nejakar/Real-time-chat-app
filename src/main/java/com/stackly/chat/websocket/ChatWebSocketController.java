package com.stackly.chat.websocket;

import com.stackly.chat.dto.ChatDtos.GroupMessageRequest;
import com.stackly.chat.dto.ChatDtos.MessageResponse;
import com.stackly.chat.dto.ChatDtos.PrivateMessageRequest;
import com.stackly.chat.entity.User;
import com.stackly.chat.exception.ResourceNotFoundException;
import com.stackly.chat.repository.UserRepository;
import com.stackly.chat.service.ChatService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

@Controller
@Validated
public class ChatWebSocketController {

    private final ChatService chatService;
    private final UserRepository userRepository;

    public ChatWebSocketController(ChatService chatService, UserRepository userRepository) {
        this.chatService = chatService;
        this.userRepository = userRepository;
    }

    @MessageMapping("/chat.private")
    public MessageResponse privateMessage(@Valid @Payload PrivateMessageRequest request, Principal principal) {
        return chatService.sendPrivateMessage(currentUser(principal), request.receiverId(), request.content());
    }

    @MessageMapping("/chat.group")
    public MessageResponse groupMessage(@Valid @Payload GroupMessageRequest request, Principal principal) {
        return chatService.sendGroupMessage(currentUser(principal), request.groupId(), request.content());
    }

    private User currentUser(Principal principal) {
        if (principal == null) {
            throw new ResourceNotFoundException("Authenticated WebSocket user not found");
        }
        return userRepository.findByEmail(principal.getName())
            .orElseThrow(() -> new ResourceNotFoundException("Authenticated WebSocket user not found"));
    }
}
