package com.stackly.chat.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.stackly.chat.entity.Message;
import com.stackly.chat.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class MessageRepositoryTest {

    @Autowired
    UserRepository userRepository;

    @Autowired
    MessageRepository messageRepository;

    @Test
    void findsPrivateConversationInBothDirections() {
        User alice = userRepository.save(user("Alice", "alice@example.com"));
        User bob = userRepository.save(user("Bob", "bob@example.com"));
        User carol = userRepository.save(user("Carol", "carol@example.com"));
        messageRepository.save(message(alice, bob, "one"));
        messageRepository.save(message(bob, alice, "two"));
        messageRepository.save(message(alice, carol, "ignored"));

        var page = messageRepository.findPrivateConversation(alice.getId(), bob.getId(), PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(Message::getContent).containsExactlyInAnyOrder("one", "two");
    }

    private User user(String name, String email) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword("encoded");
        return user;
    }

    private Message message(User sender, User receiver, String content) {
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(content);
        return message;
    }
}
