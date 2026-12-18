package com.mentorconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CodeSyncMessage {
    private String sessionId;
    private String code;
    private String language;
    private String senderEmail;
}