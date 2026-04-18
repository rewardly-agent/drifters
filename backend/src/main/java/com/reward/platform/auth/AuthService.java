package com.reward.platform.auth;

import com.reward.platform.entity.AuthUser;
import com.reward.platform.enums.Role;
import com.reward.platform.repository.AuthUserRepository;
import com.reward.platform.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder    passwordEncoder;
    private final JwtUtil            jwtUtil;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    public LoginResponse login(String username, String rawPassword) {
        AuthUser user = authUserRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!user.isActive()) {
            throw new IllegalStateException("Account is disabled. Contact an administrator.");
        }
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            log.warn("Failed login attempt for username: {}", username);
            throw new IllegalArgumentException("Invalid username or password");
        }

        String token = jwtUtil.generateToken(username, user.getRole().name());
        log.info("Login successful for user: {} (role: {})", username, user.getRole());
        return new LoginResponse(token, username, user.getRole().name(), jwtExpiration);
    }

    public Map<String, Object> register(RegisterRequest req) {
        if (authUserRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("Username '" + req.getUsername() + "' is already taken.");
        }

        Role role = req.getRole() != null ? req.getRole() : Role.ADMIN;
        AuthUser user = new AuthUser(
                req.getUsername(),
                passwordEncoder.encode(req.getPassword()),
                req.getEmail(),
                role);
        authUserRepository.save(user);

        log.info("New auth user registered: {} (role: {})", req.getUsername(), role);
        return userToMap(user);
    }

    public void changePassword(String username, String currentPassword, String newPassword) {
        AuthUser user = authUserRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        authUserRepository.save(user);
        log.info("Password changed for user: {}", username);
    }

    public void deactivate(String username) {
        AuthUser user = authUserRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        user.setActive(false);
        authUserRepository.save(user);
        log.info("Auth user deactivated: {}", username);
    }

    public void reactivate(String username) {
        AuthUser user = authUserRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        user.setActive(true);
        authUserRepository.save(user);
        log.info("Auth user reactivated: {}", username);
    }

    public List<Map<String, Object>> listUsers() {
        return authUserRepository.findAll().stream()
                .map(this::userToMap)
                .toList();
    }

    public Map<String, Object> getUser(String username) {
        AuthUser user = authUserRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        return userToMap(user);
    }

    private Map<String, Object> userToMap(AuthUser u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id",        u.getId());
        m.put("username",  u.getUsername());
        m.put("email",     u.getEmail());
        m.put("role",      u.getRole().name());
        m.put("active",    u.isActive());
        m.put("createdAt", u.getCreatedAt() != null ? u.getCreatedAt().toString() : null);
        m.put("updatedAt", u.getUpdatedAt() != null ? u.getUpdatedAt().toString() : null);
        return m;
    }
}
