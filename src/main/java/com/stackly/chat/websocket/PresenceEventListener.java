package com.stackly.chat.websocket;

import com.stackly.chat.entity.PresenceStatus;
import com.stackly.chat.service.UserService;
import java.security.Principal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
public class PresenceEventListener {

    private static final Logger log = LoggerFactory.getLogger(PresenceEventListener.class);

    private final UserService userService;

    public PresenceEventListener(UserService userService) {
        this.userService = userService;
    }

    @EventListener
    public void onConnect(SessionConnectedEvent event) {
        update(event.getUser(), PresenceStatus.ONLINE);
    }

    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        update(event.getUser(), PresenceStatus.OFFLINE);
    }

    private void update(Principal principal, PresenceStatus status) {
        if (principal == null) {
            return;
        }
        userService.updatePresence(principal.getName(), status);
        log.info("User {} is {}", principal.getName(), status);
    }
}
