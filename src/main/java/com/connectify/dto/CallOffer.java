package com.connectify.dto;

import com.connectify.model.CallSession;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CallOffer {
    private String sessionId;
    private String from;
    private String to;
    private String roomId;
    private CallSession.CallType callType;
    private RTCSessionDescription offer;
    private Long timestamp = System.currentTimeMillis();
}

