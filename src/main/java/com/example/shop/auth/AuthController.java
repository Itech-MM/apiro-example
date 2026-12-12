package com.example.shop.auth;

import com.example.shop.config.TokenService;
import com.example.shop.error.UnauthorizedException;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Map<String, String> USERS = Map.of(
            "demo", "demo123",
            "admin", "admin123"
    );

    private final TokenService tokenService;

    public AuthController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @PreAuthorize("permitAll()")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        String expected = USERS.get(request.username());
        if (expected == null || !expected.equals(request.password())) {
            throw new UnauthorizedException("Invalid username or password");
        }
        String token = tokenService.issueToken(request.username());
        return ResponseEntity.ok(new LoginResponse(token, "Bearer", 3600L, request.username()));
    }
}
