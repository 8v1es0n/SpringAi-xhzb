package com.xhzb.nursing.websocket;

import java.util.Map;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;

@Configuration
@EnableWebSocket
public class AlertWebSocketConfig implements WebSocketConfigurer {
    private final AlertWebSocketHandler handler;
    public AlertWebSocketConfig(AlertWebSocketHandler handler) { this.handler = handler; }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws/{userId}").addInterceptors(new HandshakeInterceptor() {
            @Override public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) {
                String path = request.getURI().getPath();
                String[] parts = path.split("/");
                if (parts.length < 3 || !parts[parts.length - 2].equals("ws") || !parts[parts.length - 1].matches("\\d+")) return false;
                attributes.put("userId", parts[parts.length - 1]);
                return true;
            }
            @Override public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) { }
        }).setAllowedOriginPatterns("*");
    }
}
