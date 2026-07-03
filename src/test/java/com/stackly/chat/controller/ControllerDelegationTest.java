package com.stackly.chat.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.stackly.chat.dto.ChatDtos.GroupMessageRequest;
import com.stackly.chat.dto.ChatDtos.MessageResponse;
import com.stackly.chat.dto.ChatDtos.PrivateMessageRequest;
import com.stackly.chat.dto.GroupDtos.AddMemberRequest;
import com.stackly.chat.dto.GroupDtos.CreateGroupRequest;
import com.stackly.chat.dto.GroupDtos.GroupResponse;
import com.stackly.chat.entity.MessageStatus;
import com.stackly.chat.entity.User;
import com.stackly.chat.service.ChatService;
import com.stackly.chat.service.CurrentUserService;
import com.stackly.chat.service.GroupService;
import com.stackly.chat.service.UserService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class ControllerDelegationTest {

    @Mock
    ChatService chatService;
    @Mock
    CurrentUserService currentUserService;
    @Mock
    GroupService groupService;
    @Mock
    UserService userService;

    @Test
    void chatControllerDelegatesHistoryAndSends() {
        User current = user(1L);
        ChatController controller = new ChatController(chatService, currentUserService);
        MessageResponse message = message();
        when(currentUserService.currentUser()).thenReturn(current);
        when(chatService.privateHistory(current, 2L, PageRequest.of(0, 10)))
            .thenReturn(new PageImpl<>(List.of(message)));
        when(chatService.sendPrivateMessage(current, 2L, "Hi")).thenReturn(message);
        when(chatService.sendGroupMessage(current, 3L, "Team")).thenReturn(message);

        Page<MessageResponse> history = controller.privateHistory(2L, PageRequest.of(0, 10));
        assertThat(history.getContent()).containsExactly(message);
        assertThat(controller.sendPrivate(new PrivateMessageRequest(2L, "Hi"))).isSameAs(message);
        assertThat(controller.sendGroup(new GroupMessageRequest(3L, "Team"))).isSameAs(message);
    }

    @Test
    void groupControllerDelegatesMemberActionsAndMessages() {
        User current = user(1L);
        GroupController controller = new GroupController(groupService, chatService, currentUserService);
        GroupResponse group = new GroupResponse(3L, "Team", 1L, Instant.now());
        when(currentUserService.currentUser()).thenReturn(current);
        when(groupService.createGroup("Team", current)).thenReturn(group);
        when(chatService.groupMessages(current, 3L, PageRequest.of(0, 10)))
            .thenReturn(new PageImpl<>(List.of(message())));

        assertThat(controller.createGroup(new CreateGroupRequest("Team"))).isSameAs(group);
        controller.addMember(3L, new AddMemberRequest(2L));
        controller.removeMember(3L, 2L);
        assertThat(controller.messages(3L, PageRequest.of(0, 10))).hasSize(1);
        verify(groupService).addMember(3L, 2L, current);
        verify(groupService).removeMember(3L, 2L, current);
    }

    @Test
    void userControllerDelegatesReads() {
        UserController controller = new UserController(userService);
        when(userService.getUsers()).thenReturn(List.of());
        when(userService.getOnlineUsers()).thenReturn(List.of());

        assertThat(controller.users()).isEmpty();
        assertThat(controller.onlineUsers()).isEmpty();
        controller.user(1L);
        verify(userService).getUser(1L);
    }

    private User user(Long id) {
        User user = new User();
        user.setId(id);
        user.setName("User");
        user.setEmail("user@example.com");
        user.setPassword("encoded");
        return user;
    }

    private MessageResponse message() {
        return new MessageResponse(1L, 1L, "User", 2L, null, "Hi", MessageStatus.SENT, Instant.now());
    }
}
