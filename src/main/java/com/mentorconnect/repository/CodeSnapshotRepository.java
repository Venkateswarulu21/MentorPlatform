// repository/CodeSnapshotRepository.java
package com.mentorconnect.repository;

import com.mentorconnect.entity.CodeSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import com.mentorconnect.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CodeSnapshotRepository extends JpaRepository<CodeSnapshot, Long> {
    Optional<CodeSnapshot> findBySessionId(String sessionId);
}