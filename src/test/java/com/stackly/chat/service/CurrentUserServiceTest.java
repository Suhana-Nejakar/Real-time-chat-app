package com.stackly.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.stackly.chat.entity.User;
import com.stackly.chat.exception.ResourceNotFoundException;
import com.stackly.chat.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class CurrentUserServiceTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    CurrentUserService currentUserService;

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void returnsAuthenticatedUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail("alice@example.com");
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("alice@example.com", null)
        );
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(user));

        assertThat(currentUserService.currentUser()).isSameAs(user);
    }

    @Test
    void throwsWithoutAuthentication() {
        assertThatThrownBy(() -> currentUserService.currentUser())
            .isInstanceOf(ResourceNotFoundException.class);
    }
}
