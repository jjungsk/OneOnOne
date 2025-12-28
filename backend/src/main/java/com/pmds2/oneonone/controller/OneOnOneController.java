package com.pmds2.oneonone.controller;

import com.pmds2.oneonone.dto.*;
import com.pmds2.oneonone.service.OneOnOneService;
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
@RequestMapping("/api/oneonones")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class OneOnOneController {

    private final OneOnOneService oneOnOneService;
    private final SessionService sessionService;

    private UserSession getCurrentUser(String sessionId) {
        if (sessionId == null || !sessionService.isValidSession(sessionId)) {
            throw new RuntimeException("Unauthorized");
        }
        return sessionService.getSession(sessionId);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createOneOnOne(
            @RequestBody OneOnOneRequest request,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            OneOnOneResponse response = oneOnOneService.createOneOnOne(user, request);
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

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateOneOnOne(
            @PathVariable Long id,
            @RequestBody OneOnOneRequest request,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            OneOnOneResponse response = oneOnOneService.updateOneOnOne(id, user, request);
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

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteOneOnOne(
            @PathVariable Long id,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            oneOnOneService.deleteOneOnOne(id, user);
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

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getOneOnOne(
            @PathVariable Long id,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            getCurrentUser(sessionId);
            OneOnOneResponse response = oneOnOneService.getOneOnOne(id);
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

    @PostMapping("/{id}/accept")
    public ResponseEntity<Map<String, Object>> acceptOneOnOne(
            @PathVariable Long id,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            OneOnOneResponse response = oneOnOneService.acceptOneOnOne(id, user);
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

    @PostMapping("/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectOneOnOne(
            @PathVariable Long id,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            OneOnOneResponse response = oneOnOneService.rejectOneOnOne(id, user);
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

    @GetMapping("/requested")
    public ResponseEntity<Map<String, Object>> getRequestedOneOnOnes(
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            List<OneOnOneResponse> list = oneOnOneService.getRequestedOneOnOnes(user);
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

    @GetMapping("/received")
    public ResponseEntity<Map<String, Object>> getReceivedOneOnOnes(
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            List<OneOnOneResponse> response = oneOnOneService.getReceivedOneOnOnes(user);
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

    @GetMapping("/history")
    public ResponseEntity<Map<String, Object>> getHistory(
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            List<OneOnOneResponse> list = oneOnOneService.getAllOneOnOnes(user);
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

