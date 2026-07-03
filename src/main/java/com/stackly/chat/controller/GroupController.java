package com.stackly.chat.controller;

import com.stackly.chat.dto.ChatDtos.MessageResponse;
import com.stackly.chat.dto.GroupDtos.AddMemberRequest;
import com.stackly.chat.dto.GroupDtos.CreateGroupRequest;
import com.stackly.chat.dto.GroupDtos.GroupResponse;
import com.stackly.chat.entity.User;
import com.stackly.chat.service.ChatService;
import com.stackly.chat.service.CurrentUserService;
import com.stackly.chat.service.GroupService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService groupService;
    private final ChatService chatService;
    private final CurrentUserService currentUserService;

    public GroupController(
        GroupService groupService,
        ChatService chatService,
        CurrentUserService currentUserService
    ) {
        this.groupService = groupService;
        this.chatService = chatService;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponse createGroup(@Valid @RequestBody CreateGroupRequest request) {
        return groupService.createGroup(request.name(), currentUserService.currentUser());
    }

    @PostMapping("/{groupId}/members")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addMember(@PathVariable Long groupId, @Valid @RequestBody AddMemberRequest request) {
        groupService.addMember(groupId, request.userId(), currentUserService.currentUser());
    }

    @DeleteMapping("/{groupId}/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(@PathVariable Long groupId, @PathVariable Long userId) {
        groupService.removeMember(groupId, userId, currentUserService.currentUser());
    }

    @GetMapping("/{groupId}/messages")
    public Page<MessageResponse> messages(
        @PathVariable Long groupId,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        User currentUser = currentUserService.currentUser();
        return chatService.groupMessages(currentUser, groupId, pageable);
    }
}
