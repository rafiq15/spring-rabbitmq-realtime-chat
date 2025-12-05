package com.example.chat.config;

import com.example.chat.websocket.UsernameHandshakeHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic", "/queue");
        config.setApplicationDestinationPrefixes("/app");
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Use a HandshakeHandler that maps 'username' query param to Principal
        registry.addEndpoint("/ws")
                .setHandshakeHandler(new UsernameHandshakeHandler())
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}