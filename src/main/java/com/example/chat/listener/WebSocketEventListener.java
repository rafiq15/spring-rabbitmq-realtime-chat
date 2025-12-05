package com.example.chat.listener;

import com.example.chat.service.QueueMessageService;
import com.example.chat.service.UserPresenceService;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Listens to WebSocket connect/disconnect events and broadcasts user presence.
 */
@Component
public class WebSocketEventListener {
    
    private final UserPresenceService userPresenceService;
    private final SimpMessagingTemplate messagingTemplate;
    private final QueueMessageService queueMessageService;
    
    public WebSocketEventListener(UserPresenceService userPresenceService, 
                                  SimpMessagingTemplate messagingTemplate,
                                  QueueMessageService queueMessageService) {
        this.userPresenceService = userPresenceService;
        this.messagingTemplate = messagingTemplate;
        this.queueMessageService = queueMessageService;
    }
    
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String username = headerAccessor.getUser() != null ? headerAccessor.getUser().getName() : null;
        String sessionId = headerAccessor.getSessionId();
        
        if (username != null && sessionId != null) {
            boolean wasOffline = !userPresenceService.isUserOnline(username);
            userPresenceService.addUser(username, sessionId);
            
            // Only deliver pending messages if user was completely offline
            if (wasOffline) {
                queueMessageService.deliverPendingMessages(username);
            }
            
            broadcastUserList();
        }
    }
    
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String username = headerAccessor.getUser() != null ? headerAccessor.getUser().getName() : null;
        String sessionId = headerAccessor.getSessionId();
        
        if (username != null && sessionId != null) {
            userPresenceService.removeUser(username, sessionId);
            broadcastUserList();
        }
    }
    
    private void broadcastUserList() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("users", userPresenceService.getOnlineUsers());
        messagingTemplate.convertAndSend("/topic/users", payload);
    }
}
