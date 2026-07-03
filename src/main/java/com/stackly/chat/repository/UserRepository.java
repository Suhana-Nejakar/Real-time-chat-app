package com.stackly.chat.repository;

import com.stackly.chat.entity.PresenceStatus;
import com.stackly.chat.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByPresenceStatus(PresenceStatus presenceStatus);
}
