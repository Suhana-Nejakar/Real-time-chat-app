package com.stackly.chat.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.stackly.chat.entity.ChatGroup;
import com.stackly.chat.entity.GroupMember;
import com.stackly.chat.entity.User;
import com.stackly.chat.exception.BadRequestException;
import com.stackly.chat.repository.ChatGroupRepository;
import com.stackly.chat.repository.GroupMemberRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GroupServiceTest {

    @Mock
    ChatGroupRepository groupRepository;

    @Mock
    GroupMemberRepository groupMemberRepository;

    @Mock
    UserService userService;

    @InjectMocks
    GroupService groupService;

    @Test
    void addMemberRejectsExistingMember() {
        User actor = user(1L);
        ChatGroup group = group(actor);
        when(groupRepository.findById(10L)).thenReturn(Optional.of(group));
        when(groupMemberRepository.existsByGroupIdAndUserId(10L, 1L)).thenReturn(true);
        when(userService.findUser(2L)).thenReturn(user(2L));
        when(groupMemberRepository.existsByGroupIdAndUserId(10L, 2L)).thenReturn(true);

        assertThatThrownBy(() -> groupService.addMember(10L, 2L, actor))
            .isInstanceOf(BadRequestException.class);
    }

    @Test
    void removeMemberDeletesMembershipWhenCreatorActs() {
        User creator = user(1L);
        ChatGroup group = group(creator);
        GroupMember member = new GroupMember();
        member.setGroup(group);
        member.setUser(user(2L));
        when(groupRepository.findById(10L)).thenReturn(Optional.of(group));
        when(groupMemberRepository.findByGroupIdAndUserId(10L, 2L)).thenReturn(Optional.of(member));

        groupService.removeMember(10L, 2L, creator);

        verify(groupMemberRepository).delete(member);
    }

    private ChatGroup group(User creator) {
        ChatGroup group = new ChatGroup();
        group.setId(10L);
        group.setName("Team");
        group.setCreatedBy(creator);
        return group;
    }

    private User user(Long id) {
        User user = new User();
        user.setId(id);
        user.setName("User " + id);
        user.setEmail("user" + id + "@example.com");
        user.setPassword("password");
        return user;
    }
}
