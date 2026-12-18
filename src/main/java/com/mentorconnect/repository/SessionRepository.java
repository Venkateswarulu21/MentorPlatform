package com.mentorconnect.repository;

import com.mentorconnect.entity.Session;
import com.mentorconnect.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, String> {
    Optional<Session> findByStudentAndMentor(User student, User mentor);
    List<Session> findByStudentOrMentor(User student, User mentor);
}