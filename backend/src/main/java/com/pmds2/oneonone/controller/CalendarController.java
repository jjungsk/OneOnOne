package com.pmds2.oneonone.controller;

import com.pmds2.oneonone.dto.*;
import com.pmds2.oneonone.service.CalendarService;
import com.pmds2.oneonone.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.Cookie;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/calendar")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class CalendarController {

    private final CalendarService calendarService;
    private final SessionService sessionService;

    private UserSession getCurrentUser(String sessionId) {
        if (sessionId == null || !sessionService.isValidSession(sessionId)) {
            throw new RuntimeException("Unauthorized");
        }
        return sessionService.getSession(sessionId);
    }

    @PostMapping("/events")
    public ResponseEntity<Map<String, Object>> createEvent(
            @RequestBody CalendarEventRequest request,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            CalendarEventResponse response = calendarService.createEvent(user, request);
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

    @PutMapping("/events/{id}")
    public ResponseEntity<Map<String, Object>> updateEvent(
            @PathVariable Long id,
            @RequestBody CalendarEventRequest request,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            CalendarEventResponse response = calendarService.updateEvent(id, user, request);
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

    @DeleteMapping("/events/{id}")
    public ResponseEntity<Map<String, Object>> deleteEvent(
            @PathVariable Long id,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            calendarService.deleteEvent(id, user);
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

    @GetMapping("/events/{id}")
    public ResponseEntity<Map<String, Object>> getEvent(
            @PathVariable Long id,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            getCurrentUser(sessionId);
            CalendarEventResponse response = calendarService.getEvent(id);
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

    @GetMapping("/events")
    public ResponseEntity<Map<String, Object>> getUserEvents(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            List<CalendarEventResponse> events = calendarService.getUserEvents(user, startDate, endDate);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", events);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/available-slots")
    public ResponseEntity<Map<String, Object>> getAvailableTimeSlots(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            UserSession user = getCurrentUser(sessionId);
            List<AvailableTimeSlot> slots = calendarService.getAvailableTimeSlots(user, date);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", slots);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/user/{emailId}/available-slots")
    public ResponseEntity<Map<String, Object>> getUserAvailableTimeSlots(
            @PathVariable String emailId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false, defaultValue = "30") Integer durationMinutes,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        try {
            // 상대방의 사용 가능한 시간대 조회 (1on1 신청 시 사용)
            getCurrentUser(sessionId); // 로그인 확인만
            
            List<AvailableTimeSlot> slots = calendarService.getUserAvailableTimeSlots(emailId, date, durationMinutes);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", slots);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
}

