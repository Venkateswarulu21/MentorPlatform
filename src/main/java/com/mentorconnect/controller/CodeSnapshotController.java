package com.mentorconnect.controller;
import com.mentorconnect.entity.*;
import com.mentorconnect.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sessions/{sessionId}/snapshot")
@CrossOrigin(origins = "http://localhost:3000")
public class CodeSnapshotController {

    private final CodeSnapshotService snapshotService;

    public CodeSnapshotController(CodeSnapshotService snapshotService) {
        this.snapshotService = snapshotService;
    }

    @GetMapping
    public ResponseEntity<CodeSnapshot> getSnapshot(@PathVariable String sessionId) {
        CodeSnapshot snapshot = snapshotService.getBySessionId(sessionId);
        if (snapshot == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(snapshot);
    }
}