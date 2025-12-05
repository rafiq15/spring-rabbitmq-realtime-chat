package com.example.chat.controller;

import com.example.chat.dto.CallSignal;
import com.example.chat.dto.ChatMessage;
import com.example.chat.config.RabbitConfig;
import com.example.chat.service.UserPresenceService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ChatController {

    private final RabbitTemplate rabbitTemplate;
    private final UserPresenceService userPresenceService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(RabbitTemplate rabbitTemplate, 
                         UserPresenceService userPresenceService,
                         SimpMessagingTemplate messagingTemplate) {
        this.rabbitTemplate = rabbitTemplate;
        this.userPresenceService = userPresenceService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.send")
    public void sendMessage(ChatMessage msg) {
        String routingKey = "user." + msg.getTo();
        rabbitTemplate.convertAndSend(RabbitConfig.CHAT_EXCHANGE, routingKey, msg);
    }
    
    @MessageMapping("/call.signal")
    public void handleCallSignal(CallSignal signal) {
        // Forward call signaling to the target user
        messagingTemplate.convertAndSendToUser(signal.getTo(), "/queue/call", signal);
    }
    
    @GetMapping("/api/users")
    @ResponseBody
    public Map<String, Object> getOnlineUsers() {
        Map<String, Object> response = new HashMap<>();
        response.put("users", userPresenceService.getOnlineUsers());
        return response;
    }
    
    @GetMapping("/api/users/all")
    @ResponseBody
    public List<Map<String, Object>> getAllUsers() {
        return userPresenceService.getAllUsersWithStatus();
    }
}
