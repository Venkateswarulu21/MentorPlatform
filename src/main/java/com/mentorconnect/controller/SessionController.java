package com.mentorconnect.controller;

import com.mentorconnect.dto.PairSessionRequest;
import com.mentorconnect.dto.SessionDto;
import com.mentorconnect.dto.UserSummaryDto;
import com.mentorconnect.entity.Role;
import com.mentorconnect.entity.Session;
import com.mentorconnect.entity.SessionStatus;
import com.mentorconnect.entity.User;
import com.mentorconnect.repository.SessionRepository;
import com.mentorconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;

    @GetMapping("/mentors")
    public ResponseEntity<List<UserSummaryDto>> listMentors() {
        List<UserSummaryDto> mentors = userRepository.findByRole(Role.MENTOR).stream()
                .map(u -> new UserSummaryDto(u.getId(), u.getName(), u.getEmail(), u.getRole()))
                .toList();
        return ResponseEntity.ok(mentors);
    }

    @GetMapping("/students")
    public ResponseEntity<List<UserSummaryDto>> listStudents() {
        List<UserSummaryDto> students = userRepository.findByRole(Role.STUDENT).stream()
                .map(u -> new UserSummaryDto(u.getId(), u.getName(), u.getEmail(), u.getRole()))
                .toList();
        return ResponseEntity.ok(students);
    }

    @PostMapping("/pair")
    @Transactional
    public ResponseEntity<?> pairSession(
            @RequestBody PairSessionRequest req,
            Authentication authentication
    ) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (req.peerEmail() == null || req.peerEmail().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "peerEmail is required"));
        }

        User currentUser = userRepository.findByEmail(authentication.getName()).orElse(null);
        User peerUser = userRepository.findByEmail(req.peerEmail().trim().toLowerCase()).orElse(null);

        if (currentUser == null || peerUser == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
        }

        User student;
        User mentor;

        if (currentUser.getRole() == Role.STUDENT && peerUser.getRole() == Role.MENTOR) {
            student = currentUser;
            mentor = peerUser;
        } else if (currentUser.getRole() == Role.MENTOR && peerUser.getRole() == Role.STUDENT) {
            mentor = currentUser;
            student = peerUser;
        } else {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Pairing must be between a STUDENT and a MENTOR"));
        }

        Session session = sessionRepository.findByStudentAndMentor(student, mentor)
                .orElseGet(() -> {
                    Session s = Session.builder()
                            .student(student)
                            .mentor(mentor)
                            .status(SessionStatus.ACTIVE)
                            .build();
                    return sessionRepository.save(s);
                });

        return ResponseEntity.ok(toDto(session));
    }

    @GetMapping("/my")
    @Transactional(readOnly = true)
    public ResponseEntity<?> mySessions(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        User currentUser = userRepository.findByEmail(authentication.getName()).orElse(null);
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        List<SessionDto> list = sessionRepository.findByStudentOrMentor(currentUser, currentUser)
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(list);
    }

    private SessionDto toDto(Session s) {
        User mentor = s.getMentor();
        User student = s.getStudent();
        return new SessionDto(
                s.getId(),
                mentor != null ? mentor.getId() : null,
                mentor != null ? mentor.getName() : null,
                mentor != null ? mentor.getEmail() : null,
                student != null ? student.getId() : null,
                student != null ? student.getName() : null,
                student != null ? student.getEmail() : null,
                s.getStatus()
        );
    }
}