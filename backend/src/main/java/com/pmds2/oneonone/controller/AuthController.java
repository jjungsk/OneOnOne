package com.pmds2.oneonone.controller;

import com.pmds2.oneonone.dto.LoginRequest;
import com.pmds2.oneonone.dto.UserSession;
import com.pmds2.oneonone.entity.User;
import com.pmds2.oneonone.repository.UserRepository;
import com.pmds2.oneonone.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class AuthController {

    private final UserRepository userRepository;
    private final SessionService sessionService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request, HttpServletResponse response) {
        Optional<User> userOpt = userRepository.findByEmailId(request.getEmailId());

        if (userOpt.isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "사용자를 찾을 수 없습니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        User user = userOpt.get();
        UserSession userSession = new UserSession(
                user.getBu(),
                user.getEmplid(),
                user.getRcd(),
                user.getEmailId(),
                user.getName(),
                user.getCompanyName(),
                user.getDeptId(),
                user.getDeptName(),
                user.getPosition(),
                user.getAge()
        );

        String sessionId = sessionService.createSession(userSession);

        // 쿠키에 세션 ID 저장
        Cookie cookie = new Cookie("SESSION_ID", sessionId);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24); // 24시간
        response.addCookie(cookie);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("sessionId", sessionId);
        result.put("user", userSession);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(@CookieValue(value = "SESSION_ID", required = false) String sessionId,
                                                       HttpServletResponse response) {
        if (sessionId != null) {
            sessionService.removeSession(sessionId);
        }

        // 쿠키 삭제
        Cookie cookie = new Cookie("SESSION_ID", null);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "로그아웃되었습니다.");
        return ResponseEntity.ok(result);
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(@CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        if (sessionId == null || !sessionService.isValidSession(sessionId)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        UserSession userSession = sessionService.getSession(sessionId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("user", userSession);
        return ResponseEntity.ok(result);
    }
}

