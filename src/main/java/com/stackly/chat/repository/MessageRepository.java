package com.stackly.chat.repository;

import com.stackly.chat.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("""
        select m from Message m
        where m.group is null and
              ((m.sender.id = :currentUserId and m.receiver.id = :otherUserId)
               or (m.sender.id = :otherUserId and m.receiver.id = :currentUserId))
        order by m.createdAt desc
        """)
    Page<Message> findPrivateConversation(
        @Param("currentUserId") Long currentUserId,
        @Param("otherUserId") Long otherUserId,
        Pageable pageable
    );

    Page<Message> findByGroupIdOrderByCreatedAtDesc(Long groupId, Pageable pageable);
}
