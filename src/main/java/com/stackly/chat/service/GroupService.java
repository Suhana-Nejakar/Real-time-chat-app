package com.stackly.chat.service;

import com.stackly.chat.dto.GroupDtos.GroupResponse;
import com.stackly.chat.entity.ChatGroup;
import com.stackly.chat.entity.GroupMember;
import com.stackly.chat.entity.User;
import com.stackly.chat.exception.BadRequestException;
import com.stackly.chat.exception.ForbiddenException;
import com.stackly.chat.exception.ResourceNotFoundException;
import com.stackly.chat.repository.ChatGroupRepository;
import com.stackly.chat.repository.GroupMemberRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GroupService {

    private static final Logger log = LoggerFactory.getLogger(GroupService.class);

    private final ChatGroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserService userService;

    public GroupService(
        ChatGroupRepository groupRepository,
        GroupMemberRepository groupMemberRepository,
        UserService userService
    ) {
        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.userService = userService;
    }

    @Transactional
    public GroupResponse createGroup(String name, User creator) {
        ChatGroup group = new ChatGroup();
        group.setName(name.trim());
        group.setCreatedBy(creator);
        ChatGroup saved = groupRepository.save(group);
        addMemberInternal(saved, creator);
        log.info("Created group {} by user {}", saved.getId(), creator.getId());
        return GroupResponse.from(saved);
    }

    @Transactional
    public void addMember(Long groupId, Long userId, User actor) {
        ChatGroup group = findGroup(groupId);
        assertMember(groupId, actor.getId());
        User user = userService.findUser(userId);
        addMemberInternal(group, user);
    }

    @Transactional
    public void removeMember(Long groupId, Long userId, User actor) {
        ChatGroup group = findGroup(groupId);
        if (!group.getCreatedBy().getId().equals(actor.getId()) && !actor.getId().equals(userId)) {
            throw new ForbiddenException("Only the group creator or the member can remove membership");
        }
        GroupMember member = groupMemberRepository.findByGroupIdAndUserId(group.getId(), userId)
            .orElseThrow(() -> new ResourceNotFoundException("Group member not found"));
        groupMemberRepository.delete(member);
        log.info("Removed user {} from group {}", userId, groupId);
    }

    @Transactional(readOnly = true)
    public ChatGroup findGroup(Long groupId) {
        return groupRepository.findById(groupId)
            .orElseThrow(() -> new ResourceNotFoundException("Group not found: " + groupId));
    }

    @Transactional(readOnly = true)
    public void assertMember(Long groupId, Long userId) {
        if (!groupMemberRepository.existsByGroupIdAndUserId(groupId, userId)) {
            throw new ForbiddenException("User is not a member of this group");
        }
    }

    private void addMemberInternal(ChatGroup group, User user) {
        if (groupMemberRepository.existsByGroupIdAndUserId(group.getId(), user.getId())) {
            throw new BadRequestException("User is already a group member");
        }
        GroupMember member = new GroupMember();
        member.setGroup(group);
        member.setUser(user);
        groupMemberRepository.save(member);
        log.info("Added user {} to group {}", user.getId(), group.getId());
    }
}
