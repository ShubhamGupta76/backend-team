package com.connectify.service;

import com.connectify.dto.*;
import com.connectify.model.CallSession;
import com.connectify.model.Room;
import com.connectify.model.User;
import com.connectify.repository.CallSessionRepository;
import com.connectify.repository.RoomRepository;
import com.connectify.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebRTCService {

    private final CallSessionRepository callSessionRepository;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final WebSocketService webSocketService;

    @Transactional
    public CallSession initiateCall(Long initiatorId, Long recipientId, Long roomId, CallSession.CallType callType) {
        User initiator = userRepository.findById(initiatorId)
                .orElseThrow(() -> new RuntimeException("Initiator not found"));

        String sessionId = UUID.randomUUID().toString();
        CallSession callSession = new CallSession();
        callSession.setSessionId(sessionId);
        callSession.setCallType(callType);
        callSession.setStatus(CallSession.CallStatus.INITIATED);
        callSession.setInitiator(initiator);
        callSession.setCreatedAt(LocalDateTime.now());

        if (roomId != null) {
            Room room = roomRepository.findById(roomId)
                    .orElseThrow(() -> new RuntimeException("Room not found"));
            callSession.setRoom(room);
        }

        callSession.getParticipants().add(initiator);
        if (recipientId != null) {
            User recipient = userRepository.findById(recipientId)
                    .orElseThrow(() -> new RuntimeException("Recipient not found"));
            callSession.getParticipants().add(recipient);
        }

        CallSession savedSession = callSessionRepository.save(callSession);

        // Send call initiation via WebSocket
        WebSocketMessage message = new WebSocketMessage();
        message.setType(WebSocketMessage.MessageType.CALL_INITIATE);
        message.setFrom(initiatorId.toString());
        message.setTo(recipientId != null ? recipientId.toString() : null);
        message.setRoomId(roomId != null ? roomId.toString() : null);
        message.setData(savedSession);

        if (recipientId != null) {
            webSocketService.sendToUser(recipientId.toString(), message);
        } else if (roomId != null) {
            webSocketService.sendToRoom(roomId.toString(), message);
        }

        return savedSession;
    }

    @Transactional
    public void handleOffer(String sessionId, String from, String to, RTCSessionDescription offer) {
        log.info("Handling offer for session {} from {} to {}", sessionId, from, to);

        CallOffer callOffer = new CallOffer();
        callOffer.setSessionId(sessionId);
        callOffer.setFrom(from);
        callOffer.setTo(to);
        callOffer.setOffer(offer);

        WebSocketMessage message = new WebSocketMessage();
        message.setType(WebSocketMessage.MessageType.OFFER);
        message.setFrom(from);
        message.setTo(to);
        message.setData(callOffer);

        webSocketService.sendToUser(to, message);
    }

    @Transactional
    public void handleAnswer(String sessionId, String from, String to, RTCSessionDescription answer) {
        log.info("Handling answer for session {} from {} to {}", sessionId, from, to);

        CallOffer callAnswer = new CallOffer();
        callAnswer.setSessionId(sessionId);
        callAnswer.setFrom(from);
        callAnswer.setTo(to);
        callAnswer.setOffer(answer);

        WebSocketMessage message = new WebSocketMessage();
        message.setType(WebSocketMessage.MessageType.ANSWER);
        message.setFrom(from);
        message.setTo(to);
        message.setData(callAnswer);

        webSocketService.sendToUser(to, message);
    }

    @Transactional
    public void handleICECandidate(String sessionId, String from, String to, ICECandidate candidate) {
        log.info("Handling ICE candidate for session {} from {} to {}", sessionId, from, to);

        WebSocketMessage message = new WebSocketMessage();
        message.setType(WebSocketMessage.MessageType.ICE_CANDIDATE);
        message.setFrom(from);
        message.setTo(to);
        message.setData(candidate);

        webSocketService.sendToUser(to, message);
    }

    @Transactional
    public void acceptCall(String sessionId, Long userId) {
        CallSession callSession = callSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Call session not found"));

        callSession.setStatus(CallSession.CallStatus.ACTIVE);
        callSession.setStartedAt(LocalDateTime.now());
        callSessionRepository.save(callSession);

        WebSocketMessage message = new WebSocketMessage();
        message.setType(WebSocketMessage.MessageType.CALL_ACCEPT);
        message.setFrom(userId.toString());
        message.setData(callSession);

        // Notify all participants
        callSession.getParticipants().forEach(participant -> {
            if (!participant.getId().equals(userId)) {
                webSocketService.sendToUser(participant.getId().toString(), message);
            }
        });
    }

    @Transactional
    public void rejectCall(String sessionId, Long userId) {
        CallSession callSession = callSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Call session not found"));

        callSession.setStatus(CallSession.CallStatus.REJECTED);
        callSession.setEndedAt(LocalDateTime.now());
        callSessionRepository.save(callSession);

        WebSocketMessage message = new WebSocketMessage();
        message.setType(WebSocketMessage.MessageType.CALL_REJECT);
        message.setFrom(userId.toString());
        message.setData(callSession);

        webSocketService.sendToUser(callSession.getInitiator().getId().toString(), message);
    }

    @Transactional
    public void endCall(String sessionId, Long userId) {
        CallSession callSession = callSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Call session not found"));

        callSession.setStatus(CallSession.CallStatus.ENDED);
        callSession.setEndedAt(LocalDateTime.now());
        
        if (callSession.getStartedAt() != null) {
            long duration = java.time.Duration.between(callSession.getStartedAt(), callSession.getEndedAt()).getSeconds();
            callSession.setDuration(duration);
        }
        
        callSessionRepository.save(callSession);

        WebSocketMessage message = new WebSocketMessage();
        message.setType(WebSocketMessage.MessageType.CALL_END);
        message.setFrom(userId.toString());
        message.setData(callSession);

        // Notify all participants
        callSession.getParticipants().forEach(participant -> {
            if (!participant.getId().equals(userId)) {
                webSocketService.sendToUser(participant.getId().toString(), message);
            }
        });
    }

    @Transactional
    public void startScreenShare(String sessionId, Long userId) {
        WebSocketMessage message = new WebSocketMessage();
        message.setType(WebSocketMessage.MessageType.SCREEN_SHARE_START);
        message.setFrom(userId.toString());
        message.setData(sessionId);

        // Broadcast to room or specific users
        CallSession callSession = callSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Call session not found"));

        if (callSession.getRoom() != null) {
            webSocketService.sendToRoom(callSession.getRoom().getId().toString(), message);
        } else {
            callSession.getParticipants().forEach(participant -> {
                if (!participant.getId().equals(userId)) {
                    webSocketService.sendToUser(participant.getId().toString(), message);
                }
            });
        }
    }

    @Transactional
    public void stopScreenShare(String sessionId, Long userId) {
        WebSocketMessage message = new WebSocketMessage();
        message.setType(WebSocketMessage.MessageType.SCREEN_SHARE_STOP);
        message.setFrom(userId.toString());
        message.setData(sessionId);

        CallSession callSession = callSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Call session not found"));

        if (callSession.getRoom() != null) {
            webSocketService.sendToRoom(callSession.getRoom().getId().toString(), message);
        } else {
            callSession.getParticipants().forEach(participant -> {
                if (!participant.getId().equals(userId)) {
                    webSocketService.sendToUser(participant.getId().toString(), message);
                }
            });
        }
    }
}

