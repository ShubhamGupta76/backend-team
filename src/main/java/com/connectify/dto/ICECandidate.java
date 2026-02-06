package com.connectify.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ICECandidate {
    private String candidate;
    private String sdpMid;
    private Integer sdpMLineIndex;
}

