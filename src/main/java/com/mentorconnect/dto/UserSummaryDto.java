package com.mentorconnect.dto;

import com.mentorconnect.entity.Role;

public record UserSummaryDto(String id, String name, String email, Role role) {}