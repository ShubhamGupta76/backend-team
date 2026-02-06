package com.connectify.service;

import com.connectify.dto.WebSocketMessage;
import com.connectify.model.Message;
import com.connectify.model.Room;
import com.connectify.model.User;
import com.connectify.repository.MessageRepository;
import com.connectify.repository.RoomRepository;
import com.connectify.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final MessageRepository messageRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final WebSocketService webSocketService;

    @Transactional
    public Message sendMessage(Long senderId, Long roomId, String content, Message.MessageType type) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Room room = null;
        if (roomId != null) {
            room = roomRepository.findById(roomId)
                    .orElseThrow(() -> new RuntimeException("Room not found"));
        }

        Message message = new Message();
        message.setContent(content);
        message.setType(type);
        message.setSender(sender);
        message.setRoom(room);
        message.setCreatedAt(LocalDateTime.now());

        Message savedMessage = messageRepository.save(message);

        // Send via WebSocket
        WebSocketMessage wsMessage = new WebSocketMessage();
        wsMessage.setType(WebSocketMessage.MessageType.CHAT_MESSAGE);
        wsMessage.setFrom(senderId.toString());
        wsMessage.setRoomId(roomId != null ? roomId.toString() : null);
        wsMessage.setData(savedMessage);

        if (room != null) {
            webSocketService.sendToRoom(roomId.toString(), wsMessage);
        }

        return savedMessage;
    }

    @Transactional
    public Message sendPrivateMessage(Long senderId, Long recipientId, String content) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() -> new RuntimeException("Recipient not found"));

        Message message = new Message();
        message.setContent(content);
        message.setType(Message.MessageType.TEXT);
        message.setSender(sender);
        message.setRecipient(recipient);
        message.setCreatedAt(LocalDateTime.now());

        Message savedMessage = messageRepository.save(message);

        // Send via WebSocket
        WebSocketMessage wsMessage = new WebSocketMessage();
        wsMessage.setType(WebSocketMessage.MessageType.CHAT_MESSAGE);
        wsMessage.setFrom(senderId.toString());
        wsMessage.setTo(recipientId.toString());
        wsMessage.setData(savedMessage);

        webSocketService.sendPrivateMessage(senderId.toString(), recipientId.toString(), wsMessage);

        return savedMessage;
    }

    public List<Message> getRoomMessages(Long roomId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return messageRepository.findByRoomIdOrderByCreatedAtDesc(roomId, pageable);
    }

    public List<Message> getPrivateMessages(Long userId1, Long userId2, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return messageRepository.findPrivateMessages(userId1, userId2, pageable);
    }

    @Transactional
    public void markAsRead(Long messageId, Long userId) {
        Optional<Message> messageOpt = messageRepository.findById(messageId);
        if (messageOpt.isPresent()) {
            Message message = messageOpt.get();
            if (message.getRecipient() != null && message.getRecipient().getId().equals(userId)) {
                message.setRead(true);
                messageRepository.save(message);
            }
        }
    }
}

