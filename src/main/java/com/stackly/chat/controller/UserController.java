package com.stackly.chat.controller;

import com.stackly.chat.dto.UserResponse;
import com.stackly.chat.service.UserService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> users() {
        return userService.getUsers();
    }

    @GetMapping("/{id}")
    public UserResponse user(@PathVariable Long id) {
        return userService.getUser(id);
    }

    @GetMapping("/online")
    public List<UserResponse> onlineUsers() {
        return userService.getOnlineUsers();
    }
}
