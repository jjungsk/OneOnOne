package com.pmds2.oneonone.controller;

import com.pmds2.oneonone.dto.OneOnOneNoteRequest;
import com.pmds2.oneonone.dto.OneOnOneNoteResponse;
import com.pmds2.oneonone.dto.UserSession;
import com.pmds2.oneonone.service.OneOnOneNoteService;
import com.pmds2.oneonone.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.Cookie;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/oneonones/{oneOnOneId}/notes")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class OneOnOneNoteController {

    private final OneOnOneNoteService noteService;
    private final SessionService sessionService;

    private UserSession getCurrentUser(String sessionId) {
        if (sessionId == null || !sessionService.isValidSession(sessionId)) {
            throw new RuntimeException("Unauthorized");
        }
        return sessionService.getSession(sessionId);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createNote(
            @PathVariable Long oneOnOneId,
            @RequestBody OneOnOneNoteRequest request,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            OneOnOneNoteResponse response = noteService.createNote(oneOnOneId, user, request);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", response);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PutMapping("/{noteId}")
    public ResponseEntity<Map<String, Object>> updateNote(
            @PathVariable Long oneOnOneId,
            @PathVariable Long noteId,
            @RequestBody OneOnOneNoteRequest request,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            OneOnOneNoteResponse response = noteService.updateNote(noteId, user, request);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", response);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @DeleteMapping("/{noteId}")
    public ResponseEntity<Map<String, Object>> deleteNote(
            @PathVariable Long oneOnOneId,
            @PathVariable Long noteId,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            noteService.deleteNote(noteId, user);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getNotes(
            @PathVariable Long oneOnOneId,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            List<OneOnOneNoteResponse> list = noteService.getNotes(oneOnOneId, user);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", list);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
}

