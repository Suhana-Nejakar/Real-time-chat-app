package com.stackly.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.stackly.chat.entity.PresenceStatus;
import com.stackly.chat.entity.User;
import com.stackly.chat.exception.ResourceNotFoundException;
import com.stackly.chat.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    UserService userService;

    @Test
    void getsUsersAndOnlineUsers() {
        User alice = user(1L, PresenceStatus.ONLINE);
        User bob = user(2L, PresenceStatus.OFFLINE);
        when(userRepository.findAll()).thenReturn(List.of(alice, bob));
        when(userRepository.findByPresenceStatus(PresenceStatus.ONLINE)).thenReturn(List.of(alice));

        assertThat(userService.getUsers()).hasSize(2);
        assertThat(userService.getOnlineUsers()).extracting("id").containsExactly(1L);
    }

    @Test
    void findUserThrowsWhenMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findUser(99L))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updatePresenceSavesExistingUser() {
        User user = user(1L, PresenceStatus.OFFLINE);
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(user));

        userService.updatePresence("alice@example.com", PresenceStatus.ONLINE);

        assertThat(user.getPresenceStatus()).isEqualTo(PresenceStatus.ONLINE);
        verify(userRepository).save(user);
    }

    private User user(Long id, PresenceStatus status) {
        User user = new User();
        user.setId(id);
        user.setName("Alice");
        user.setEmail("alice@example.com");
        user.setPassword("encoded");
        user.setPresenceStatus(status);
        return user;
    }
}
