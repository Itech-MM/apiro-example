package com.example.shop.config;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private final Map<String, String> activeTokens = new ConcurrentHashMap<>();

    public TokenService() {
        activeTokens.put("demo-static-token", "demo");
    }

    public String issueToken(String username) {
        String token = "apiro-demo-" + UUID.randomUUID();
        activeTokens.put(token, username);
        return token;
    }

    public Optional<String> resolveUsername(String token) {
        return Optional.ofNullable(activeTokens.get(token));
    }
}
