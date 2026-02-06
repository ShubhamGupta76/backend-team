package com.connectify.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RTCSessionDescription {
    private String type; // "offer" or "answer"
    private String sdp; // Session Description Protocol
}

