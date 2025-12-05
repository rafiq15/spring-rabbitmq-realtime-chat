package com.example.chat.listener;

import com.example.chat.config.RabbitConfig;
import com.example.chat.dto.ChatMessage;
import com.example.chat.service.UserPresenceService;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * Forwards messages from RabbitMQ to connected WebSocket users.
 * Messages are stored in user-specific RabbitMQ queues for offline users.
 */
@Component
public class RabbitChatListener {

    private final SimpMessagingTemplate messagingTemplate;
    private final UserPresenceService userPresenceService;
    private final RabbitTemplate rabbitTemplate;
    private final RabbitAdmin rabbitAdmin;

    public RabbitChatListener(SimpMessagingTemplate messagingTemplate,
                             UserPresenceService userPresenceService,
                             RabbitTemplate rabbitTemplate,
                             RabbitAdmin rabbitAdmin) {
        this.messagingTemplate = messagingTemplate;
        this.userPresenceService = userPresenceService;
        this.rabbitTemplate = rabbitTemplate;
        this.rabbitAdmin = rabbitAdmin;
    }

    @RabbitListener(queues = "chat.inbound")
    public void receive(ChatMessage msg) {
        // Send message to recipient
        if (userPresenceService.isUserOnline(msg.getTo())) {
            // Deliver immediately via WebSocket
            messagingTemplate.convertAndSendToUser(msg.getTo(), "/queue/messages", msg);
        } else {
            // Store in user-specific RabbitMQ queue
            String userQueue = RabbitConfig.getUserQueueName(msg.getTo());
            
            // Ensure queue exists (durable)
            Queue queue = QueueBuilder.durable(userQueue).build();
            rabbitAdmin.declareQueue(queue);
            
            // Send message to user queue
            rabbitTemplate.convertAndSend(userQueue, msg);
        }
        
        // Also send to all sender's sessions (for multi-device sync)
        if (userPresenceService.isUserOnline(msg.getFrom())) {
            messagingTemplate.convertAndSendToUser(msg.getFrom(), "/queue/messages", msg);
        }
    }
}