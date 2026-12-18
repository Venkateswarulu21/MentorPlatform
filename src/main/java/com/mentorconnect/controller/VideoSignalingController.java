package com.mentorconnect.controller;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class VideoSignalingController {

    @MessageMapping("/session/{sessionId}/video")
    @SendTo("/topic/session/{sessionId}/video")
    public Map<String, Object> handleVideoSignal(
            @DestinationVariable String sessionId,
            @Payload Map<String, Object> signal) {
        signal.put("sessionId", sessionId);
        return signal;
    }
}