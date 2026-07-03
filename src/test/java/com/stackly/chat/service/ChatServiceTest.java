package com.stackly.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.stackly.chat.entity.Message;
import com.stackly.chat.entity.User;
import com.stackly.chat.repository.MessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    MessageRepository messageRepository;

    @Mock
    UserService userService;

    @Mock
    GroupService groupService;

    @Mock
    SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    ChatService chatService;

    @Test
    void sendPrivateMessagePersistsAndBroadcastsToBothUsers() {
        User sender = user(1L, "Alice", "alice@example.com");
        User receiver = user(2L, "Bob", "bob@example.com");
        when(userService.findUser(2L)).thenReturn(receiver);
        when(messageRepository.save(any(Message.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = chatService.sendPrivateMessage(sender, 2L, " hello ");

        assertThat(response.senderId()).isEqualTo(1L);
        assertThat(response.receiverId()).isEqualTo(2L);
        assertThat(response.content()).isEqualTo("hello");
        verify(messagingTemplate).convertAndSendToUser("bob@example.com", "/queue/messages", response);
        verify(messagingTemplate).convertAndSendToUser("alice@example.com", "/queue/messages", response);
    }

    private User user(Long id, String name, String email) {
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setEmail(email);
        user.setPassword("password");
        return user;
    }
}
