package com.ordersystem.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OrderWebSocketHandler extends TextWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(OrderWebSocketHandler.class);

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, String> sessionUserMap = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String sessionId = session.getId();
        sessions.put(sessionId, session);
        logger.info("WebSocket连接建立: sessionId={}, 当前在线数={}", sessionId, sessions.size());

        Map<String, Object> handshakeAttributes = session.getAttributes();
        if (handshakeAttributes != null && handshakeAttributes.containsKey("userId")) {
            String userId = String.valueOf(handshakeAttributes.get("userId"));
            sessionUserMap.put(sessionId, userId);
            logger.info("WebSocket绑定用户: sessionId={}, userId={}", sessionId, userId);
        }

        sendMessage(session, new WebSocketMessage("CONNECTED", "连接成功", null));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        logger.debug("收到消息: sessionId={}, payload={}", session.getId(), payload);

        try {
            Map<String, Object> data = objectMapper.readValue(payload, Map.class);
            String type = (String) data.get("type");

            switch (type != null ? type : "UNKNOWN") {
                case "PING":
                    sendMessage(session, new WebSocketMessage("PONG", "pong", null));
                    break;
                case "SUBSCRIBE_ORDER":
                    String orderId = (String) data.get("orderId");
                    if (orderId != null) {
                        logger.info("客户端订阅订单: sessionId={}, orderId={}", session.getId(), orderId);
                        sendMessage(session, new WebSocketMessage("SUBSCRIBED", "已订阅订单", orderId));
                    }
                    break;
                default:
                    logger.warn("未知消息类型: sessionId={}, type={}", session.getId(), type);
            }
        } catch (Exception e) {
            logger.error("处理消息失败: sessionId={}, error={}", session.getId(), e.getMessage());
            sendMessage(session, new WebSocketMessage("ERROR", "消息处理失败", null));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String sessionId = session.getId();
        sessions.remove(sessionId);
        sessionUserMap.remove(sessionId);
        logger.info("WebSocket连接关闭: sessionId={}, status={}, 当前在线数={}",
                sessionId, status, sessions.size());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        String sessionId = session.getId();
        logger.error("WebSocket传输错误: sessionId={}, error={}", sessionId, exception.getMessage());
        sessions.remove(sessionId);
        sessionUserMap.remove(sessionId);
    }

    public void broadcastOrderUpdate(Long orderId, String status, String message) {
        WebSocketMessage wsMessage = new WebSocketMessage("ORDER_UPDATE", message,
                Map.of("orderId", orderId, "status", status));

        sessions.values().forEach(session -> {
            try {
                sendMessage(session, wsMessage);
            } catch (Exception e) {
                logger.error("推送订单更新失败: sessionId={}, error={}", session.getId(), e.getMessage());
            }
        });

        logger.info("广播订单更新: orderId={}, status={}, 接收客户端数={}",
                orderId, status, sessions.size());
    }

    public void sendOrderUpdateToUser(String userId, Long orderId, String status, String message) {
        WebSocketMessage wsMessage = new WebSocketMessage("ORDER_UPDATE", message,
                Map.of("orderId", orderId, "status", status));

        sessionUserMap.forEach((sessionId, uid) -> {
            if (userId.equals(uid)) {
                WebSocketSession session = sessions.get(sessionId);
                if (session != null && session.isOpen()) {
                    try {
                        sendMessage(session, wsMessage);
                        logger.info("定向推送订单更新: userId={}, orderId={}, status={}",
                                userId, orderId, status);
                    } catch (Exception e) {
                        logger.error("定向推送失败: sessionId={}, error={}", sessionId, e.getMessage());
                    }
                }
            }
        });
    }

    public void broadcastRealTimeDataUpdate(WebSocketMessage message) {
        sessions.values().forEach(session -> {
            try {
                sendMessage(session, message);
            } catch (Exception e) {
                logger.error("推送实时数据更新失败: sessionId={}, error={}", session.getId(), e.getMessage());
            }
        });

        logger.info("广播实时数据更新，接收客户端数={}", sessions.size());
    }

    private void sendMessage(WebSocketSession session, WebSocketMessage message) {
        try {
            if (session.isOpen()) {
                String json = objectMapper.writeValueAsString(message);
                session.sendMessage(new TextMessage(json));
            }
        } catch (IOException e) {
            logger.error("发送消息失败: sessionId={}, error={}", session.getId(), e.getMessage());
        }
    }

    public int getActiveConnections() {
        return sessions.size();
    }

    public static class WebSocketMessage {
        private String type;
        private String message;
        private Object data;

        public WebSocketMessage() {}

        public WebSocketMessage(String type, String message, Object data) {
            this.type = type;
            this.message = message;
            this.data = data;
        }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }
    }
}