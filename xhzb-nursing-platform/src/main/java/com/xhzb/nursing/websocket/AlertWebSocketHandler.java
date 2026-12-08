package com.xhzb.nursing.websocket;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Slf4j
@Component
public class AlertWebSocketHandler extends TextWebSocketHandler {
    private final ConcurrentHashMap<String, Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String userId = userId(session);
        if (userId == null) { log.error("WebSocket握手缺少userId，拒绝连接：sessionId={}", session.getId()); close(session); return; }
        sessions.computeIfAbsent(userId, key -> new CopyOnWriteArraySet<>()).add(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String userId = userId(session);
        if (userId != null) sessions.computeIfPresent(userId, (key, set) -> { set.remove(session); return set.isEmpty() ? null : set; });
    }

    public void sendToUser(Long userId, String json) {
        Set<WebSocketSession> targets = sessions.get(String.valueOf(userId));
        if (targets == null || targets.isEmpty()) { log.warn("值班人未建立WebSocket连接：userId={}, 当前在线用户={}", userId, sessions.keySet()); return; }
        for (WebSocketSession session : targets) {
            try { if (session.isOpen()) session.sendMessage(new TextMessage(json)); }
            catch (IOException e) { log.error("发送报警WebSocket消息失败：userId={}, sessionId={}", userId, session.getId(), e); }
        }
    }

    private String userId(WebSocketSession session) {
        Object value = session.getAttributes().get("userId");
        return value == null ? null : value.toString();
    }

    private void close(WebSocketSession session) {
        try { session.close(CloseStatus.BAD_DATA); } catch (IOException e) { log.error("关闭非法WebSocket连接失败", e); }
    }
}
