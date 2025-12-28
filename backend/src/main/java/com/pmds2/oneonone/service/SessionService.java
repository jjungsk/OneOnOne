package com.pmds2.oneonone.service;

import com.pmds2.oneonone.dto.UserSession;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionService {

    private final Map<String, UserSession> sessions = new ConcurrentHashMap<>();

    public String createSession(UserSession userSession) {
        String sessionId = UUID.randomUUID().toString();
        sessions.put(sessionId, userSession);
        return sessionId;
    }

    public UserSession getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    public void removeSession(String sessionId) {
        sessions.remove(sessionId);
    }

    public boolean isValidSession(String sessionId) {
        return sessionId != null && sessions.containsKey(sessionId);
    }
}

