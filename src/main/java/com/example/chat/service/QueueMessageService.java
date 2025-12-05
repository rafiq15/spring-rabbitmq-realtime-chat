package com.example.chat.service;

import com.example.chat.config.RabbitConfig;
import com.example.chat.dto.ChatMessage;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Properties;

@Service
public class QueueMessageService {
    
    private final RabbitTemplate rabbitTemplate;
    private final SimpMessagingTemplate messagingTemplate;
    private final RabbitAdmin rabbitAdmin;
    
    public QueueMessageService(RabbitTemplate rabbitTemplate, 
                              SimpMessagingTemplate messagingTemplate,
                              RabbitAdmin rabbitAdmin) {
        this.rabbitTemplate = rabbitTemplate;
        this.messagingTemplate = messagingTemplate;
        this.rabbitAdmin = rabbitAdmin;
    }
    
    /**
     * Deliver all pending messages from user's RabbitMQ queue
     */
    public void deliverPendingMessages(String username) {
        // Small delay to ensure client subscription is ready
        new Thread(() -> {
            try {
                Thread.sleep(500); // Wait 500ms for subscription
                
                String userQueue = RabbitConfig.getUserQueueName(username);
                
                // Check if queue exists before trying to consume
                Properties queueProperties = rabbitAdmin.getQueueProperties(userQueue);
                if (queueProperties == null) {
                    // Queue doesn't exist, no pending messages
                    return;
                }
                
                // Consume all messages from the user's queue
                ChatMessage message;
                while ((message = (ChatMessage) rabbitTemplate.receiveAndConvert(userQueue)) != null) {
                    // Send to user via WebSocket
                    messagingTemplate.convertAndSendToUser(username, "/queue/messages", message);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                // Log error but don't crash
                System.err.println("Error delivering pending messages for " + username + ": " + e.getMessage());
            }
        }).start();
    }
}
