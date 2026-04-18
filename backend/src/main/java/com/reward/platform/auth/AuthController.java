package com.reward.platform.auth;

import com.reward.platform.model.ApiResponse;
import com.reward.platform.security.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final JwtUtil     jwtUtil;

    // ── Login ────────────────────────────────────────────────────────────────

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest req) {
        try {
            LoginResponse resp = authService.login(req.getUsername(), req.getPassword());
            return ResponseEntity.ok(ApiResponse.success(resp, "Login successful"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(403).body(ApiResponse.error(e.getMessage(), "AUTH_DISABLED"));
        } catch (IllegalArgumentException e) {
            log.warn("Login failed for: {}", req.getUsername());
            return ResponseEntity.status(401).body(ApiResponse.error(e.getMessage(), "AUTH_001"));
        }
    }

    // ── Register ─────────────────────────────────────────────────────────────

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Map<String, Object>>> register(@Valid @RequestBody RegisterRequest req) {
        try {
            Map<String, Object> user = authService.register(req);
            return ResponseEntity.ok(ApiResponse.success(user, "User registered successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(409).body(ApiResponse.error(e.getMessage(), "AUTH_USERNAME_TAKEN"));
        }
    }

    // ── Validate token ────────────────────────────────────────────────────────

    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateToken(
            @RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token    = authHeader.substring(7);
                String username = jwtUtil.extractUsername(token);
                String role     = jwtUtil.extractRole(token);

                if (jwtUtil.validateToken(token, username)) {
                    return ResponseEntity.ok(ApiResponse.success(
                            Map.of("username", username, "role", role), "Token is valid"));
                }
            }
            return ResponseEntity.status(401).body(ApiResponse.error("Invalid token", "AUTH_002"));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(ApiResponse.error("Token validation failed", "AUTH_003"));
        }
    }

    // ── Current user info ─────────────────────────────────────────────────────

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> me(
            @RequestHeader("Authorization") String authHeader) {
        try {
            String token    = authHeader.substring(7);
            String username = jwtUtil.extractUsername(token);
            Map<String, Object> user = authService.getUser(username);
            return ResponseEntity.ok(ApiResponse.success(user, "Current user"));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized", "AUTH_004"));
        }
    }

    // ── List all auth users ────────────────────────────────────────────────────

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> listUsers() {
        List<Map<String, Object>> users = authService.listUsers();
        return ResponseEntity.ok(ApiResponse.success(users, users.size() + " auth users found"));
    }

    // ── Change password ────────────────────────────────────────────────────────

    @PutMapping("/users/{username}/password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @PathVariable String username,
            @Valid @RequestBody ChangePasswordRequest req) {
        try {
            authService.changePassword(username, req.getCurrentPassword(), req.getNewPassword());
            return ResponseEntity.ok(ApiResponse.success("OK", "Password changed successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400).body(ApiResponse.error(e.getMessage(), "AUTH_PWD_001"));
        }
    }

    // ── Deactivate / reactivate ────────────────────────────────────────────────

    @DeleteMapping("/users/{username}")
    public ResponseEntity<ApiResponse<String>> deactivate(@PathVariable String username) {
        try {
            authService.deactivate(username);
            return ResponseEntity.ok(ApiResponse.success("OK", username + " deactivated"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(ApiResponse.error(e.getMessage(), "AUTH_005"));
        }
    }

    @PutMapping("/users/{username}/reactivate")
    public ResponseEntity<ApiResponse<String>> reactivate(@PathVariable String username) {
        try {
            authService.reactivate(username);
            return ResponseEntity.ok(ApiResponse.success("OK", username + " reactivated"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(ApiResponse.error(e.getMessage(), "AUTH_006"));
        }
    }
}
