package com.connectify.service;

import com.connectify.dto.WebSocketMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendToUser(String userId, WebSocketMessage message) {
        log.info("Sending message to user {}: {}", userId, message.getType());
        messagingTemplate.convertAndSendToUser(userId, "/queue/messages", message);
    }

    public void sendToRoom(String roomId, WebSocketMessage message) {
        log.info("Sending message to room {}: {}", roomId, message.getType());
        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
    }

    public void sendToAll(WebSocketMessage message) {
        log.info("Broadcasting message: {}", message.getType());
        messagingTemplate.convertAndSend("/topic/broadcast", message);
    }

    public void sendPrivateMessage(String from, String to, WebSocketMessage message) {
        log.info("Sending private message from {} to {}", from, to);
        message.setFrom(from);
        message.setTo(to);
        sendToUser(to, message);
    }
}

