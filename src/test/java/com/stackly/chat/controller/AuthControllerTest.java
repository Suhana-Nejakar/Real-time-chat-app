package com.stackly.chat.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.stackly.chat.dto.AuthDtos.AuthResponse;
import com.stackly.chat.dto.UserResponse;
import com.stackly.chat.entity.PresenceStatus;
import com.stackly.chat.security.JwtAuthenticationFilter;
import com.stackly.chat.service.AuthService;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    AuthService authService;

    @MockBean
    JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void registerReturnsCreatedAuthResponse() throws Exception {
        when(authService.register(any())).thenReturn(new AuthResponse(
            "jwt",
            new UserResponse(1L, "Alice", "alice@example.com", PresenceStatus.OFFLINE, Instant.now())
        ));

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Alice\",\"email\":\"alice@example.com\",\"password\":\"password123\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.token").value("jwt"))
            .andExpect(jsonPath("$.user.email").value("alice@example.com"));
    }
}
