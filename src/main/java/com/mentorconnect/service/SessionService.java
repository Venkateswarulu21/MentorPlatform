package com.mentorconnect.service;

import com.mentorconnect.dto.SessionResponse;
import com.mentorconnect.entity.Session;
import com.mentorconnect.entity.SessionStatus;
import com.mentorconnect.entity.User;
import com.mentorconnect.repository.SessionRepository;
import com.mentorconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;

    @Transactional
    public SessionResponse createSession(String callerEmail) {
        User mentor = userRepository.findByEmail(callerEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + callerEmail));

        Session session = Session.builder()
                .mentor(mentor)
                .status(SessionStatus.SCHEDULED)
                .build();

        Session saved = sessionRepository.save(session);
        return toResponse(saved);
    }

    @Transactional
    public SessionResponse joinSession(String sessionId, String callerEmail) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));

        if (session.getStatus() == SessionStatus.COMPLETED) {
            throw new IllegalStateException("Session has already ended");
        }

        User joiner = userRepository.findByEmail(callerEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + callerEmail));

        // If someone other than the mentor joins, assign them as student
        if (!joiner.getId().equals(session.getMentor().getId()) && session.getStudent() == null) {
            session.setStudent(joiner);
        }

        session.setStatus(SessionStatus.ACTIVE);
        Session updated = sessionRepository.save(session);
        return toResponse(updated);
    }

    @Transactional
    public SessionResponse endSession(String sessionId, String callerEmail) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));

        User caller = userRepository.findByEmail(callerEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + callerEmail));

        boolean isMentor = caller.getId().equals(session.getMentor().getId());
        boolean isStudent = session.getStudent() != null && caller.getId().equals(session.getStudent().getId());
        if (!isMentor && !isStudent) {
            throw new SecurityException("Only participants of this session can end it");
        }

        session.setStatus(SessionStatus.COMPLETED);
        Session updated = sessionRepository.save(session);
        return toResponse(updated);
    }

    @Transactional(readOnly = true)
    public SessionResponse getSessionById(String sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));
        return toResponse(session);
    }

    private SessionResponse toResponse(Session session) {
        return SessionResponse.builder()
                .id(session.getId())
                .mentorId(session.getMentor().getId())
                .mentorEmail(session.getMentor().getEmail())
                .studentId(session.getStudent() != null ? session.getStudent().getId() : null)
                .studentEmail(session.getStudent() != null ? session.getStudent().getEmail() : null)
                .status(session.getStatus())
                .createdAt(session.getCreatedAt())
                .build();
    }
}