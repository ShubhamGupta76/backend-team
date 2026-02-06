package com.connectify.controller;

import com.connectify.model.CallSession;
import com.connectify.service.WebRTCService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/calls")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CallController {

    private final WebRTCService webRTCService;

    @PostMapping("/initiate")
    public ResponseEntity<CallSession> initiateCall(
            @RequestParam Long initiatorId,
            @RequestParam(required = false) Long recipientId,
            @RequestParam(required = false) Long roomId,
            @RequestParam String callType) {
        CallSession.CallType type = CallSession.CallType.valueOf(callType.toUpperCase());
        CallSession callSession = webRTCService.initiateCall(initiatorId, recipientId, roomId, type);
        return ResponseEntity.ok(callSession);
    }

    @PostMapping("/{sessionId}/accept")
    public ResponseEntity<Void> acceptCall(
            @PathVariable String sessionId,
            @RequestParam Long userId) {
        webRTCService.acceptCall(sessionId, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{sessionId}/reject")
    public ResponseEntity<Void> rejectCall(
            @PathVariable String sessionId,
            @RequestParam Long userId) {
        webRTCService.rejectCall(sessionId, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{sessionId}/end")
    public ResponseEntity<Void> endCall(
            @PathVariable String sessionId,
            @RequestParam Long userId) {
        webRTCService.endCall(sessionId, userId);
        return ResponseEntity.ok().build();
    }
}

