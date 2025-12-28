package com.pmds2.oneonone.controller;

import com.pmds2.oneonone.dto.UserResponse;
import com.pmds2.oneonone.dto.UserSession;
import com.pmds2.oneonone.repository.UserRepository;
import com.pmds2.oneonone.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.Cookie;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class UserController {

    private final UserRepository userRepository;
    private final SessionService sessionService;

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchUsers(
            @RequestParam String name,
            @CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        
        if (sessionId == null || !sessionService.isValidSession(sessionId)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(401).body(error);
        }

        List<UserResponse> users = userRepository.findByNameContainingIgnoreCase(name).stream()
                .map(UserResponse::fromEntity)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("users", users);
        return ResponseEntity.ok(result);
    }
}

