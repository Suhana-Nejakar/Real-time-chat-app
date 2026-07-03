package com.stackly.chat.service;

import com.stackly.chat.dto.UserResponse;
import com.stackly.chat.entity.PresenceStatus;
import com.stackly.chat.entity.User;
import com.stackly.chat.exception.ResourceNotFoundException;
import com.stackly.chat.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsers() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        return UserResponse.from(findUser(id));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getOnlineUsers() {
        return userRepository.findByPresenceStatus(PresenceStatus.ONLINE).stream()
            .map(UserResponse::from)
            .toList();
    }

    @Transactional
    public void updatePresence(String email, PresenceStatus status) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.setPresenceStatus(status);
            userRepository.save(user);
        });
    }

    public User findUser(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }
}
