package com.stackly.chat.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void mapsKnownExceptionsToHttpStatuses() {
        assertThat(handler.handleNotFound(new ResourceNotFoundException("missing")).getStatusCode().value()).isEqualTo(404);
        assertThat(handler.handleBadRequest(new BadRequestException("bad")).getStatusCode().value()).isEqualTo(400);
        assertThat(handler.handleForbidden(new ForbiddenException("no")).getStatusCode().value()).isEqualTo(403);
        assertThat(handler.handleBadCredentials().getStatusCode().value()).isEqualTo(401);
    }

    @Test
    void mapsUnexpectedErrors() {
        var response = handler.handleUnexpected(new IllegalStateException("boom"));

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().message()).isEqualTo("Unexpected server error");
    }
}
