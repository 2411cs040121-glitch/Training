package com.bloodbank.service;

import com.bloodbank.model.User;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionService {

    // Maps token -> User
    private final Map<String, User> sessionStore = new ConcurrentHashMap<>();

    public String createSession(User user) {
        String token = UUID.randomUUID().toString();
        sessionStore.put(token, user);
        return token;
    }

    public User getUser(String token) {
        if (token == null) return null;
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return sessionStore.get(token);
    }

    public void removeSession(String token) {
        if (token == null) return;
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        sessionStore.remove(token);
    }

    public boolean isValid(String token) {
        return getUser(token) != null;
    }

    public boolean hasRole(String token, String role) {
        User user = getUser(token);
        return user != null && user.getRole().equalsIgnoreCase(role);
    }
}
