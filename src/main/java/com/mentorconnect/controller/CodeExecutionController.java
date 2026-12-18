package com.mentorconnect.controller;

import com.mentorconnect.dto.ExecuteCodeRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/sessions")
@CrossOrigin(origins = "http://localhost:3000")
public class CodeExecutionController {

    @PostMapping("/{sessionId}/execute")
    public ResponseEntity<?> executeCode(
            @PathVariable String sessionId,
            @RequestBody ExecuteCodeRequest req) {

        String lang = req.getLanguage() == null ? "" : req.getLanguage().trim().toLowerCase();
        String code = req.getCode() == null ? "" : req.getCode();

        try {
            String output = switch (lang) {
                case "python", "py" -> runProcess("python", code, "script.py");
                case "javascript", "js" -> runProcess("node", code, "script.js");
                case "java" -> runJava(code);
                default -> "Unsupported language: " + lang + " (use python, javascript, or java)";
            };
            return ResponseEntity.ok(Map.of("output", output));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("output", "Execution error: " + e.getMessage()));
        }
    }

    private String runProcess(String command, String code, String fileName) throws Exception {
        Path tempDir = Files.createTempDirectory("mentorconnect-");
        try {
            Path file = tempDir.resolve(fileName);
            Files.writeString(file, code, StandardCharsets.UTF_8);

            ProcessBuilder pb = new ProcessBuilder(command, file.toAbsolutePath().toString());
            pb.directory(tempDir.toFile());
            pb.redirectErrorStream(true);

            Process process = pb.start();
            boolean finished = process.waitFor(5, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return "Execution timed out (5s limit).";
            }
            return readStream(process);
        } finally {
            deleteRecursively(tempDir);
        }
    }

    private String runJava(String code) throws Exception {
        Path tempDir = Files.createTempDirectory("mentorconnect-java-");
        try {
            Path javaFile = tempDir.resolve("Main.java");
            Files.writeString(javaFile, code, StandardCharsets.UTF_8);

            Process compile = new ProcessBuilder("javac", javaFile.toAbsolutePath().toString())
                    .directory(tempDir.toFile())
                    .redirectErrorStream(true)
                    .start();
            if (!compile.waitFor(5, TimeUnit.SECONDS)) {
                compile.destroyForcibly();
                return "Compilation timed out.";
            }
            String compileOut = readStream(compile);
            if (compile.exitValue() != 0) {
                return "Compile Error:\n" + compileOut;
            }

            Process run = new ProcessBuilder("java", "-cp", tempDir.toAbsolutePath().toString(), "Main")
                    .directory(tempDir.toFile())
                    .redirectErrorStream(true)
                    .start();
            if (!run.waitFor(5, TimeUnit.SECONDS)) {
                run.destroyForcibly();
                return "Execution timed out (5s limit).";
            }
            return readStream(run);
        } finally {
            deleteRecursively(tempDir);
        }
    }

    private String readStream(Process process) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString().isEmpty() ? "(No output)" : sb.toString();
    }

    private void deleteRecursively(Path dir) {
        try {
            Files.walk(dir)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(p -> {
                        try { Files.deleteIfExists(p); } catch (Exception ignored) {}
                    });
        } catch (Exception ignored) {}
    }
}