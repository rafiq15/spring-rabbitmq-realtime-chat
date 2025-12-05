package com.example.chat.websocket;

import org.springframework.web.socket.server.support.DefaultHandshakeHandler;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;

import java.security.Principal;
import java.util.Map;

/**
 * Simple HandshakeHandler that extracts 'username' query param and exposes it as Principal.
 * Dev-only: replace with proper authentication for production.
 */
public class UsernameHandshakeHandler extends DefaultHandshakeHandler {

    @Override
    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler, Map<String, Object> attributes) {
        String query = request.getURI().getQuery();
        if (query != null) {
            for (String part : query.split("&")) {
                String[] kv = part.split("=", 2);
                if (kv.length == 2 && "username".equals(kv[0])) {
                    final String username = java.net.URLDecoder.decode(kv[1], java.nio.charset.StandardCharsets.UTF_8);
                    return new Principal() {
                        @Override
                        public String getName() { return username; }
                    };
                }
            }
        }
        return super.determineUser(request, wsHandler, attributes);
    }
}