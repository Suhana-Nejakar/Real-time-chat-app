package com.stackly.chat.service;

import com.stackly.chat.dto.ChatDtos.MessageResponse;
import com.stackly.chat.entity.ChatGroup;
import com.stackly.chat.entity.Message;
import com.stackly.chat.entity.MessageStatus;
import com.stackly.chat.entity.User;
import com.stackly.chat.repository.MessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private final MessageRepository messageRepository;
    private final UserService userService;
    private final GroupService groupService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatService(
        MessageRepository messageRepository,
        UserService userService,
        GroupService groupService,
        SimpMessagingTemplate messagingTemplate
    ) {
        this.messageRepository = messageRepository;
        this.userService = userService;
        this.groupService = groupService;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public MessageResponse sendPrivateMessage(User sender, Long receiverId, String content) {
        User receiver = userService.findUser(receiverId);
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(content.trim());
        message.setStatus(MessageStatus.SENT);
        Message saved = messageRepository.save(message);
        MessageResponse response = MessageResponse.from(saved);
        messagingTemplate.convertAndSendToUser(receiver.getEmail(), "/queue/messages", response);
        messagingTemplate.convertAndSendToUser(sender.getEmail(), "/queue/messages", response);
        log.info("Private message {} sent from {} to {}", saved.getId(), sender.getId(), receiverId);
        return response;
    }

    @Transactional
    public MessageResponse sendGroupMessage(User sender, Long groupId, String content) {
        ChatGroup group = groupService.findGroup(groupId);
        groupService.assertMember(groupId, sender.getId());
        Message message = new Message();
        message.setSender(sender);
        message.setGroup(group);
        message.setContent(content.trim());
        message.setStatus(MessageStatus.SENT);
        Message saved = messageRepository.save(message);
        MessageResponse response = MessageResponse.from(saved);
        messagingTemplate.convertAndSend("/topic/groups/" + groupId, response);
        log.info("Group message {} sent from {} to group {}", saved.getId(), sender.getId(), groupId);
        return response;
    }

    @Transactional(readOnly = true)
    public Page<MessageResponse> privateHistory(User currentUser, Long otherUserId, Pageable pageable) {
        userService.findUser(otherUserId);
        return messageRepository.findPrivateConversation(currentUser.getId(), otherUserId, pageable)
            .map(MessageResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<MessageResponse> groupMessages(User currentUser, Long groupId, Pageable pageable) {
        groupService.assertMember(groupId, currentUser.getId());
        return messageRepository.findByGroupIdOrderByCreatedAtDesc(groupId, pageable)
            .map(MessageResponse::from);
    }
}
