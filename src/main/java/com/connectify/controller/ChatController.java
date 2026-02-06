package com.connectify.controller;

import com.connectify.model.Message;
import com.connectify.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/room/{roomId}")
    public ResponseEntity<Message> sendRoomMessage(
            @PathVariable Long roomId,
            @RequestParam Long senderId,
            @RequestBody String content) {
        Message message = chatService.sendMessage(senderId, roomId, content, Message.MessageType.TEXT);
        return ResponseEntity.ok(message);
    }

    @PostMapping("/private")
    public ResponseEntity<Message> sendPrivateMessage(
            @RequestParam Long senderId,
            @RequestParam Long recipientId,
            @RequestBody String content) {
        Message message = chatService.sendPrivateMessage(senderId, recipientId, content);
        return ResponseEntity.ok(message);
    }

    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<Message>> getRoomMessages(
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "50") int limit) {
        List<Message> messages = chatService.getRoomMessages(roomId, limit);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/private")
    public ResponseEntity<List<Message>> getPrivateMessages(
            @RequestParam Long userId1,
            @RequestParam Long userId2,
            @RequestParam(defaultValue = "50") int limit) {
        List<Message> messages = chatService.getPrivateMessages(userId1, userId2, limit);
        return ResponseEntity.ok(messages);
    }

    @PutMapping("/{messageId}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable Long messageId,
            @RequestParam Long userId) {
        chatService.markAsRead(messageId, userId);
        return ResponseEntity.ok().build();
    }
}

