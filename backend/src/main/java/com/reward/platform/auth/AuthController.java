package com.reward.platform.auth;

import com.reward.platform.model.ApiResponse;
import com.reward.platform.security.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final JwtUtil jwtUtil;

    @Value("${admin.username}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPassword;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("Login attempt for user: {}", loginRequest.getUsername());

        if (adminUsername.equals(loginRequest.getUsername()) &&
                adminPassword.equals(loginRequest.getPassword())) {

            String token = jwtUtil.generateToken(loginRequest.getUsername());
            LoginResponse loginResponse = new LoginResponse(token, loginRequest.getUsername(), jwtExpiration);

            log.info("Login successful for user: {}", loginRequest.getUsername());
            return ResponseEntity.ok(ApiResponse.success(loginResponse, "Login successful"));
        }

        log.warn("Login failed for user: {}", loginRequest.getUsername());
        return ResponseEntity.status(401)
                .body(ApiResponse.error("Invalid credentials", "AUTH_001"));
    }

    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<String>> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                String username = jwtUtil.extractUsername(token);

                if (jwtUtil.validateToken(token, username)) {
                    return ResponseEntity.ok(ApiResponse.success(username, "Token is valid"));
                }
            }
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Invalid token", "AUTH_002"));
        } catch (Exception e) {
            log.error("Token validation error", e);
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Token validation failed", "AUTH_003"));
        }
    }
}
