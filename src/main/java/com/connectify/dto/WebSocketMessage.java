package com.connectify.dto;

import com.connectify.model.CallSession;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessage {
    private MessageType type;
    private String from;
    private String to;
    private String roomId;
    private Object data;
    private Long timestamp = System.currentTimeMillis();

    public enum MessageType {
        // Chat messages
        CHAT_MESSAGE,
        MESSAGE_READ,
        TYPING_START,
        TYPING_STOP,
        
        // WebRTC signaling
        OFFER,
        ANSWER,
        ICE_CANDIDATE,
        
        // Call management
        CALL_INITIATE,
        CALL_ACCEPT,
        CALL_REJECT,
        CALL_END,
        CALL_PARTICIPANT_JOINED,
        CALL_PARTICIPANT_LEFT,
        
        // Screen sharing
        SCREEN_SHARE_START,
        SCREEN_SHARE_STOP,
        
        // User presence
        USER_ONLINE,
        USER_OFFLINE,
        USER_TYPING,
        
        // Room events
        ROOM_JOINED,
        ROOM_LEFT,
        ROOM_MEMBER_ADDED,
        ROOM_MEMBER_REMOVED,
        
        // Error
        ERROR
    }
}

