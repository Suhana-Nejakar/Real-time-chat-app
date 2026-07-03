package com.stackly.chat.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.stackly.chat.entity.User;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    @Test
    void generatesAndValidatesToken() {
        JwtService jwtService = new JwtService(
            "TestJwtSecretKeyForRealtimeChatApplicationThatIsLongEnoughForHS256",
            3600000
        );
        User user = new User();
        user.setId(1L);
        user.setName("Alice");
        user.setEmail("alice@example.com");
        user.setPassword("encoded");

        String token = jwtService.generateToken(user);

        assertThat(jwtService.extractUsername(token)).isEqualTo("alice@example.com");
        assertThat(jwtService.isTokenValid(token, user)).isTrue();
    }
}
