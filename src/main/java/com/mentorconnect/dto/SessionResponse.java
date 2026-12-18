package com.mentorconnect.dto;

import com.mentorconnect.entity.SessionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionResponse {
    private String id;
    private String mentorId;
    private String mentorEmail;
    private String studentId;
    private String studentEmail;
    private SessionStatus status;
    private LocalDateTime createdAt;
}