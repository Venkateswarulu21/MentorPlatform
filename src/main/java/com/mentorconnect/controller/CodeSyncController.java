package com.mentorconnect.controller;

import com.mentorconnect.service.CodeSnapshotService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.Map;

@Controller
public class CodeSyncController {

    private final SimpMessagingTemplate messagingTemplate;
    private final CodeSnapshotService snapshotService;

    public CodeSyncController(
            SimpMessagingTemplate messagingTemplate,
            CodeSnapshotService snapshotService
    ) {
        this.messagingTemplate = messagingTemplate;
        this.snapshotService = snapshotService;
    }

    @MessageMapping("/session/{sessionId}/code")
    public void syncCode(
            @DestinationVariable String sessionId,
            @Payload Map<String, Object> payload
    ) {
        Map<String, Object> safePayload = payload != null
                ? new HashMap<>(payload)
                : new HashMap<>();

        String code = safePayload.get("code") != null
                ? safePayload.get("code").toString()
                : "";
        String language = safePayload.get("language") != null
                ? safePayload.get("language").toString()
                : "java";
        String senderEmail = safePayload.get("senderEmail") != null
                ? safePayload.get("senderEmail").toString()
                : "";

        safePayload.put("code", code);
        safePayload.put("language", language);
        safePayload.put("senderEmail", senderEmail);

        snapshotService.saveOrUpdate(sessionId, code, language, senderEmail);

        messagingTemplate.convertAndSend(
                "/topic/session/" + sessionId + "/code",
                (Object) safePayload
        );
    }
}