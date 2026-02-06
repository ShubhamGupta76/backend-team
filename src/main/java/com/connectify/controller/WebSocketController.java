package com.connectify.controller;

import com.connectify.dto.*;
import com.connectify.service.ChatService;
import com.connectify.service.WebRTCService;
import com.connectify.service.WebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {

    private final ChatService chatService;
    private final WebRTCService webRTCService;
    private final WebSocketService webSocketService;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload WebSocketMessage message, SimpMessageHeaderAccessor headerAccessor) {
        log.info("Received chat message: {}", message);
        
        String userId = headerAccessor.getUser() != null ? 
            headerAccessor.getUser().getName() : message.getFrom();
        
        if (message.getRoomId() != null) {
            chatService.sendMessage(
                Long.parseLong(userId),
                Long.parseLong(message.getRoomId()),
                (String) message.getData(),
                com.connectify.model.Message.MessageType.TEXT
            );
        } else if (message.getTo() != null) {
            chatService.sendPrivateMessage(
                Long.parseLong(userId),
                Long.parseLong(message.getTo()),
                (String) message.getData()
            );
        }
    }

    @MessageMapping("/webrtc.offer")
    public void handleOffer(@Payload Map<String, Object> payload, SimpMessageHeaderAccessor headerAccessor) {
        log.info("Received WebRTC offer: {}", payload);
        
        String from = headerAccessor.getUser() != null ? 
            headerAccessor.getUser().getName() : (String) payload.get("from");
        String to = (String) payload.get("to");
        String sessionId = (String) payload.get("sessionId");
        
        Map<String, Object> offerData = (Map<String, Object>) payload.get("offer");
        RTCSessionDescription offer = new RTCSessionDescription(
            (String) offerData.get("type"),
            (String) offerData.get("sdp")
        );
        
        webRTCService.handleOffer(sessionId, from, to, offer);
    }

    @MessageMapping("/webrtc.answer")
    public void handleAnswer(@Payload Map<String, Object> payload, SimpMessageHeaderAccessor headerAccessor) {
        log.info("Received WebRTC answer: {}", payload);
        
        String from = headerAccessor.getUser() != null ? 
            headerAccessor.getUser().getName() : (String) payload.get("from");
        String to = (String) payload.get("to");
        String sessionId = (String) payload.get("sessionId");
        
        Map<String, Object> answerData = (Map<String, Object>) payload.get("answer");
        RTCSessionDescription answer = new RTCSessionDescription(
            (String) answerData.get("type"),
            (String) answerData.get("sdp")
        );
        
        webRTCService.handleAnswer(sessionId, from, to, answer);
    }

    @MessageMapping("/webrtc.ice-candidate")
    public void handleICECandidate(@Payload Map<String, Object> payload, SimpMessageHeaderAccessor headerAccessor) {
        log.info("Received ICE candidate: {}", payload);
        
        String from = headerAccessor.getUser() != null ? 
            headerAccessor.getUser().getName() : (String) payload.get("from");
        String to = (String) payload.get("to");
        String sessionId = (String) payload.get("sessionId");
        
        Map<String, Object> candidateData = (Map<String, Object>) payload.get("candidate");
        ICECandidate candidate = new ICECandidate(
            (String) candidateData.get("candidate"),
            (String) candidateData.get("sdpMid"),
            candidateData.get("sdpMLineIndex") != null ? 
                ((Number) candidateData.get("sdpMLineIndex")).intValue() : null
        );
        
        webRTCService.handleICECandidate(sessionId, from, to, candidate);
    }

    @MessageMapping("/call.initiate")
    public void initiateCall(@Payload Map<String, Object> payload, SimpMessageHeaderAccessor headerAccessor) {
        log.info("Received call initiation: {}", payload);
        
        Long initiatorId = Long.parseLong(headerAccessor.getUser() != null ? 
            headerAccessor.getUser().getName() : (String) payload.get("from"));
        Long recipientId = payload.get("to") != null ? 
            Long.parseLong((String) payload.get("to")) : null;
        Long roomId = payload.get("roomId") != null ? 
            Long.parseLong((String) payload.get("roomId")) : null;
        
        String callTypeStr = (String) payload.get("callType");
        com.connectify.model.CallSession.CallType callType = 
            com.connectify.model.CallSession.CallType.valueOf(callTypeStr.toUpperCase());
        
        webRTCService.initiateCall(initiatorId, recipientId, roomId, callType);
    }

    @MessageMapping("/call.accept")
    public void acceptCall(@Payload Map<String, Object> payload, SimpMessageHeaderAccessor headerAccessor) {
        log.info("Received call acceptance: {}", payload);
        
        String sessionId = (String) payload.get("sessionId");
        Long userId = Long.parseLong(headerAccessor.getUser() != null ? 
            headerAccessor.getUser().getName() : (String) payload.get("userId"));
        
        webRTCService.acceptCall(sessionId, userId);
    }

    @MessageMapping("/call.reject")
    public void rejectCall(@Payload Map<String, Object> payload, SimpMessageHeaderAccessor headerAccessor) {
        log.info("Received call rejection: {}", payload);
        
        String sessionId = (String) payload.get("sessionId");
        Long userId = Long.parseLong(headerAccessor.getUser() != null ? 
            headerAccessor.getUser().getName() : (String) payload.get("userId"));
        
        webRTCService.rejectCall(sessionId, userId);
    }

    @MessageMapping("/call.end")
    public void endCall(@Payload Map<String, Object> payload, SimpMessageHeaderAccessor headerAccessor) {
        log.info("Received call end: {}", payload);
        
        String sessionId = (String) payload.get("sessionId");
        Long userId = Long.parseLong(headerAccessor.getUser() != null ? 
            headerAccessor.getUser().getName() : (String) payload.get("userId"));
        
        webRTCService.endCall(sessionId, userId);
    }

    @MessageMapping("/screenshare.start")
    public void startScreenShare(@Payload Map<String, Object> payload, SimpMessageHeaderAccessor headerAccessor) {
        log.info("Received screen share start: {}", payload);
        
        String sessionId = (String) payload.get("sessionId");
        Long userId = Long.parseLong(headerAccessor.getUser() != null ? 
            headerAccessor.getUser().getName() : (String) payload.get("userId"));
        
        webRTCService.startScreenShare(sessionId, userId);
    }

    @MessageMapping("/screenshare.stop")
    public void stopScreenShare(@Payload Map<String, Object> payload, SimpMessageHeaderAccessor headerAccessor) {
        log.info("Received screen share stop: {}", payload);
        
        String sessionId = (String) payload.get("sessionId");
        Long userId = Long.parseLong(headerAccessor.getUser() != null ? 
            headerAccessor.getUser().getName() : (String) payload.get("userId"));
        
        webRTCService.stopScreenShare(sessionId, userId);
    }
}

