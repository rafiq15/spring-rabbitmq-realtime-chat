package com.example.chat.service;

import com.example.chat.entity.User;
import com.example.chat.repository.UserRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Tracks online users in the chat application.
 * Supports multiple concurrent sessions per user.
 */
@Service
public class UserPresenceService {
    
    // Map of username -> Set of session IDs
    private final Map<String, Set<String>> userSessions = new ConcurrentHashMap<>();
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    
    public UserPresenceService(UserRepository userRepository, SimpMessagingTemplate messagingTemplate) {
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }
    
    @Transactional
    public void addUser(String username, String sessionId) {
        userSessions.computeIfAbsent(username, k -> ConcurrentHashMap.newKeySet()).add(sessionId);
        
        // Update database (only if this is the first session)
        userRepository.findByUsername(username).ifPresent(user -> {
            user.setIsOnline(true);
            user.setLastSeen(LocalDateTime.now());
            userRepository.save(user);
        });
        
        // Broadcast user list update
        broadcastUserList();
    }
    
    @Transactional
    public void removeUser(String username, String sessionId) {
        Set<String> sessions = userSessions.get(username);
        if (sessions != null) {
            sessions.remove(sessionId);
            
            // Only mark user as offline if no sessions remain
            if (sessions.isEmpty()) {
                userSessions.remove(username);
                
                // Update database
                userRepository.findByUsername(username).ifPresent(user -> {
                    user.setIsOnline(false);
                    user.setLastSeen(LocalDateTime.now());
                    userRepository.save(user);
                });
            }
        }
        
        // Broadcast user list update
        broadcastUserList();
    }
    
    public Set<String> getOnlineUsers() {
        return Set.copyOf(userSessions.keySet());
    }
    
    public boolean isUserOnline(String username) {
        return userSessions.containsKey(username) && !userSessions.get(username).isEmpty();
    }
    
    public List<Map<String, Object>> getAllUsersWithStatus() {
        List<User> users = userRepository.findAllByOrderByUsernameAsc();
        return users.stream()
                .map(user -> {
                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("username", user.getUsername());
                    userMap.put("email", user.getEmail());
                    userMap.put("fullName", user.getFullName());
                    userMap.put("isOnline", user.getIsOnline());
                    return userMap;
                })
                .collect(Collectors.toList());
    }
    
    private void broadcastUserList() {
        Map<String, Object> message = new HashMap<>();
        message.put("users", getOnlineUsers());
        messagingTemplate.convertAndSend("/topic/users", message);
    }
}
