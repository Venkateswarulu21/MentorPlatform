package com.mentorconnect.service;
import com.mentorconnect.entity.CodeSnapshot;
import com.mentorconnect.repository.CodeSnapshotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
public class CodeSnapshotService {

    private final CodeSnapshotRepository repository;

    public CodeSnapshotService(CodeSnapshotRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CodeSnapshot saveOrUpdate(String sessionId, String code, String language, String senderEmail) {
        CodeSnapshot snapshot = repository.findBySessionId(sessionId)
                .orElseGet(() -> {
                    CodeSnapshot s = new CodeSnapshot();
                    s.setSessionId(sessionId);
                    return s;
                });

        snapshot.setCode(code != null ? code : "");
        if (language != null && !language.isBlank()) {
            snapshot.setLanguage(language);
        }
        snapshot.setLastUpdatedBy(senderEmail);
        snapshot.setUpdatedAt(Instant.now());

        return repository.save(snapshot);
    }

    @Transactional(readOnly = true)
    public CodeSnapshot getBySessionId(String sessionId) {
        return repository.findBySessionId(sessionId).orElse(null);
    }
}