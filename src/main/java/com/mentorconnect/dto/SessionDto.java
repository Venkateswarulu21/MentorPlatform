package com.mentorconnect.dto;

import com.mentorconnect.entity.Role;
import com.mentorconnect.entity.SessionStatus;


public record SessionDto(
        String id,
        String mentorId,
        String mentorName,
        String mentorEmail,
        String studentId,
        String studentName,
        String studentEmail,
        SessionStatus status
) {}