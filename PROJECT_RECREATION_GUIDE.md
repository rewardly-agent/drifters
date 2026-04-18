# Complete Project Recreation Guide: Rewardly - Xoxoday Reward Platform

## Project Overview

**Project Name**: Rewardly (Reward Platform)  
**Purpose**: A complete reward management platform that integrates with Xoxoday API for managing gift cards, points, and vouchers with JWT-based authentication.

**Tech Stack**:
- **Backend**: Java 17, Spring Boot 3.2.0, Spring Security, JWT (jjwt 0.12.3)
- **Frontend**: HTML5, CSS3, Vanilla JavaScript
- **Build Tool**: Maven 3.9+
- **Authentication**: JWT (JSON Web Tokens) with 24-hour expiry
- **External API**: Xoxoday GraphQL-style API

---

## Part 1: Project Structure Setup

### Step 1: Create Root Directory Structure

```bash
mkdir reward-platform
cd reward-platform
```

Create the following directory structure:

```
reward-platform/
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/
│   │       │       └── reward/
│   │       │           └── platform/
│   │       │               ├── config/
│   │       │               ├── security/
│   │       │               ├── auth/
│   │       │               ├── controller/
│   │       │               ├── service/
│   │       │               └── model/
│   │       └── resources/
│   └── pom.xml
├── frontend/
│   ├── login.html
│   ├── index.html
│   ├── styles.css
│   └── script.js
├── README.md
├── TECHNICAL_README.md
├── XOXODAY_SETUP.md
├── start-backend.sh
├── start-frontend.sh
└── .gitignore
```

---

## Part 2: Backend Implementation

### Step 2: Create Maven Configuration (pom.xml)

**Location**: `backend/pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
        <relativePath/>
    </parent>

    <groupId>com.reward</groupId>
    <artifactId>reward-platform</artifactId>
    <version>1.0.0</version>
    <name>Reward Platform</name>
    <description>Reward Platform with Xoxoday Integration</description>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <!-- Spring Boot Web -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Spring Boot Validation -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- HTTP Client -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webflux</artifactId>
        </dependency>

        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <version>1.18.32</version>
            <optional>true</optional>
        </dependency>

        <!-- Spring Boot DevTools -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>

        <!-- Spring Boot Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>

        <!-- Spring Security -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>

        <!-- JWT -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>0.12.3</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>0.12.3</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>0.12.3</version>
            <scope>runtime</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>17</source>
                    <target>17</target>
                    <annotationProcessorPaths>
                        <path>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                            <version>1.18.32</version>
                        </path>
                    </annotationProcessorPaths>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### Step 3: Application Configuration

**Location**: `backend/src/main/resources/application.properties`

```properties
# Server Configuration
server.port=8080
spring.application.name=reward-platform

# Xoxoday API Configuration
xoxoday.api.base-url=https://stagingstores.xoxoday.com/chef/v1
xoxoday.api.oauth-url=https://stagingstores.xoxoday.com/chef/v1/oauth
xoxoday.api.client-id=YOUR_CLIENT_ID_HERE
xoxoday.api.secret=YOUR_SECRET_HERE
xoxoday.api.access-token=YOUR_ACCESS_TOKEN_HERE

# CORS Configuration
cors.allowed-origins=http://localhost:3000,http://localhost:8080,http://127.0.0.1:8080

# Logging
logging.level.com.reward.platform=DEBUG
logging.level.org.springframework.web=INFO

# JWT Configuration
jwt.secret=rewardly-secret-key-for-jwt-token-generation-min-256-bits-long
jwt.expiration=86400000

# Admin Credentials (Change in production!)
admin.username=admin
admin.password=admin
```

**IMPORTANT**: Replace `YOUR_CLIENT_ID_HERE`, `YOUR_SECRET_HERE`, and `YOUR_ACCESS_TOKEN_HERE` with your actual Xoxoday credentials.

### Step 4: Main Application Class

**Location**: `backend/src/main/java/com/reward/platform/RewardPlatformApplication.java`

```java
package com.reward.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RewardPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(RewardPlatformApplication.class, args);
    }
}
```

### Step 5: Configuration Classes

#### XoxodayConfig.java
**Location**: `backend/src/main/java/com/reward/platform/config/XoxodayConfig.java`

```java
package com.reward.platform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "xoxoday.api")
@Data
public class XoxodayConfig {
    private String baseUrl;
    private String oauthUrl;
    private String clientId;
    private String secret;
    private String accessToken;
}
```

#### WebConfig.java
**Location**: `backend/src/main/java/com/reward/platform/config/WebConfig.java`

```java
package com.reward.platform.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig {

    @Value("${cors.allowed-origins}")
    private String allowedOrigins;

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins(allowedOrigins.split(","))
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}
```

### Step 6: Security Components

#### JwtUtil.java
**Location**: `backend/src/main/java/com/reward/platform/security/JwtUtil.java`

```java
package com.reward.platform.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, username);
    }

    private String createToken(Map<String, Object> claims, String subject) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS384)
                .compact();
    }

    public Boolean validateToken(String token, String username) {
        final String extractedUsername = extractUsername(token);
        return (extractedUsername.equals(username) && !isTokenExpired(token));
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public Date extractExpiration(String token) {
        return extractAllClaims(token).getExpiration();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
}
```

#### JwtAuthenticationFilter.java
**Location**: `backend/src/main/java/com/reward/platform/security/JwtAuthenticationFilter.java`

```java
package com.reward.platform.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        final String authorizationHeader = request.getHeader("Authorization");

        String username = null;
        String jwt = null;

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7);
            try {
                username = jwtUtil.extractUsername(jwt);
            } catch (Exception e) {
                logger.error("JWT Token extraction failed", e);
            }
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            if (jwtUtil.validateToken(jwt, username)) {
                UsernamePasswordAuthenticationToken authenticationToken =
                        new UsernamePasswordAuthenticationToken(username, null, new ArrayList<>());
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}
```

#### SecurityConfig.java
**Location**: `backend/src/main/java/com/reward/platform/security/SecurityConfig.java`

```java
package com.reward.platform.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/rewards/**").authenticated()
                        .anyRequest().permitAll()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
```

### Step 7: Authentication Components

#### LoginRequest.java
**Location**: `backend/src/main/java/com/reward/platform/auth/LoginRequest.java`

```java
package com.reward.platform.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;
}
```

#### LoginResponse.java
**Location**: `backend/src/main/java/com/reward/platform/auth/LoginResponse.java`

```java
package com.reward.platform.auth;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String username;
    private long expiresIn;
}
```

#### AuthController.java
**Location**: `backend/src/main/java/com/reward/platform/auth/AuthController.java`

```java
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
```

### Step 8: Model Classes

#### ApiResponse.java
**Location**: `backend/src/main/java/com/reward/platform/model/ApiResponse.java`

```java
package com.reward.platform.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private String errorCode;

    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, message, data, null);
    }

    public static <T> ApiResponse<T> error(String message, String errorCode) {
        return new ApiResponse<>(false, message, null, errorCode);
    }
}
```

#### VoucherRequest.java
**Location**: `backend/src/main/java/com/reward/platform/model/VoucherRequest.java`

```java
package com.reward.platform.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VoucherRequest {
    @NotBlank(message = "Product ID is required")
    private String productId;

    @NotNull(message = "Value is required")
    @Min(value = 1, message = "Value must be at least 1")
    private Integer value;

    @NotBlank(message = "Currency is required")
    private String currency;

    @NotBlank(message = "User email is required")
    private String userEmail;
}
```

#### RedeemPointsRequest.java
**Location**: `backend/src/main/java/com/reward/platform/model/RedeemPointsRequest.java`

```java
package com.reward.platform.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RedeemPointsRequest {
    @NotBlank(message = "User ID is required")
    private String userId;

    @NotNull(message = "Points is required")
    @Min(value = 1, message = "Points must be at least 1")
    private Integer points;

    @NotBlank(message = "Voucher code is required")
    private String voucherCode;

    private String email;
}
```

#### UserBalance.java
**Location**: `backend/src/main/java/com/reward/platform/model/UserBalance.java`

```java
package com.reward.platform.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserBalance {
    private String userId;
    private Integer totalPoints;
    private Integer availablePoints;
    private Integer redeemedPoints;
    private String currency;
}
```

#### VoucherInfo.java
**Location**: `backend/src/main/java/com/reward/platform/model/VoucherInfo.java`

```java
package com.reward.platform.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VoucherInfo {
    private String voucherCode;
    private String productName;
    private Integer value;
    private String currency;
    private String expiryDate;
    private String status;
}
```

### Step 9: Service Layer

#### XoxodayService.java
**Location**: `backend/src/main/java/com/reward/platform/service/XoxodayService.java`

```java
package com.reward.platform.service;

import com.reward.platform.config.XoxodayConfig;
import com.reward.platform.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class XoxodayService {

    private final XoxodayConfig xoxodayConfig;
    private final WebClient.Builder webClientBuilder;

    private String cachedAccessToken;
    private long tokenExpiryTime = 0;

    private String getAccessToken() {
        // Use pre-configured access token if available
        if (xoxodayConfig.getAccessToken() != null && !xoxodayConfig.getAccessToken().isEmpty()) {
            log.info("Using pre-configured access token");
            return xoxodayConfig.getAccessToken();
        }

        // Check if cached token is still valid
        if (cachedAccessToken != null && System.currentTimeMillis() < tokenExpiryTime) {
            return cachedAccessToken;
        }

        log.info("Fetching new OAuth access token from Xoxoday");

        try {
            String auth = xoxodayConfig.getClientId() + ":" + xoxodayConfig.getSecret();
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());

            WebClient client = webClientBuilder
                    .baseUrl(xoxodayConfig.getOauthUrl())
                    .build();

            Map<String, Object> response = client
                    .post()
                    .uri("/token")
                    .header(HttpHeaders.AUTHORIZATION, "Basic " + encodedAuth)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response != null && response.containsKey("access_token")) {
                cachedAccessToken = (String) response.get("access_token");

                // Set expiry time (default to 15 days if not provided)
                Object expiresIn = response.get("expires_in");
                long expirySeconds = expiresIn != null ? Long.parseLong(expiresIn.toString()) : 1296000;
                tokenExpiryTime = System.currentTimeMillis() + (expirySeconds * 1000) - 60000; // Refresh 1 min early

                log.info("Successfully obtained access token, expires in {} seconds", expirySeconds);
                return cachedAccessToken;
            } else {
                throw new RuntimeException("Failed to obtain access token: Invalid response");
            }
        } catch (Exception e) {
            log.error("Error obtaining access token", e);
            throw new RuntimeException("Failed to obtain access token: " + e.getMessage());
        }
    }

    private WebClient getWebClient() {
        String accessToken = getAccessToken();

        return webClientBuilder
                .baseUrl(xoxodayConfig.getBaseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public Map<String, Object> getVoucherCatalog() {
        log.info("Fetching voucher catalog from Xoxoday");
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("query", "plumProAPI.query.catalogProducts");
            requestBody.put("tag", "plumProAPI");
            requestBody.put("variables", new HashMap<>());

            return getWebClient()
                    .post()
                    .uri("/oauth/api")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.error("Error fetching voucher catalog", e);
            throw new RuntimeException("Failed to fetch voucher catalog: " + e.getMessage());
        }
    }

    public Map<String, Object> getUserBalance(String userId) {
        log.info("Fetching balance for user: {}", userId);
        try {
            Map<String, Object> variables = new HashMap<>();
            Map<String, Object> data = new HashMap<>();
            data.put("userId", userId);
            variables.put("data", data);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("query", "plumProAPI.query.getUserBalance");
            requestBody.put("tag", "plumProAPI");
            requestBody.put("variables", variables);

            return getWebClient()
                    .post()
                    .uri("/oauth/api")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.error("Error fetching user balance for userId: {}", userId, e);
            throw new RuntimeException("Failed to fetch user balance: " + e.getMessage());
        }
    }

    public Map<String, Object> redeemVoucher(VoucherRequest request) {
        log.info("Redeeming voucher for product: {}", request.getProductId());

        Map<String, Object> orderData = new HashMap<>();
        orderData.put("productId", request.getProductId());
        orderData.put("quantity", "1");
        orderData.put("denomination", request.getValue().toString());
        orderData.put("email", request.getUserEmail());
        orderData.put("contact", "");
        orderData.put("poNumber", "");
        orderData.put("tag", "");
        orderData.put("notifyReceiverEmail", 1);

        Map<String, Object> variables = new HashMap<>();
        variables.put("data", orderData);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("query", "plumProAPI.mutation.placeOrder");
        requestBody.put("tag", "plumProAPI");
        requestBody.put("variables", variables);

        try {
            return getWebClient()
                    .post()
                    .uri("/oauth/api")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.error("Error redeeming voucher", e);
            throw new RuntimeException("Failed to redeem voucher: " + e.getMessage());
        }
    }

    public Map<String, Object> issuePoints(String userId, Integer points, String description) {
        log.info("Issuing {} points to user: {}", points, userId);

        Map<String, Object> pointsData = new HashMap<>();
        pointsData.put("userId", userId);
        pointsData.put("points", points);
        pointsData.put("description", description);

        Map<String, Object> variables = new HashMap<>();
        variables.put("data", pointsData);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("query", "plumProAPI.mutation.issuePoints");
        requestBody.put("tag", "plumProAPI");
        requestBody.put("variables", variables);

        try {
            return getWebClient()
                    .post()
                    .uri("/oauth/api")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.error("Error issuing points", e);
            throw new RuntimeException("Failed to issue points: " + e.getMessage());
        }
    }

    public Map<String, Object> deductPoints(RedeemPointsRequest request) {
        log.info("Deducting {} points from user: {}", request.getPoints(), request.getUserId());

        Map<String, Object> pointsData = new HashMap<>();
        pointsData.put("userId", request.getUserId());
        pointsData.put("points", request.getPoints());
        pointsData.put("voucherCode", request.getVoucherCode());

        if (request.getEmail() != null) {
            pointsData.put("email", request.getEmail());
        }

        Map<String, Object> variables = new HashMap<>();
        variables.put("data", pointsData);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("query", "plumProAPI.mutation.deductPoints");
        requestBody.put("tag", "plumProAPI");
        requestBody.put("variables", variables);

        try {
            return getWebClient()
                    .post()
                    .uri("/oauth/api")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.error("Error deducting points", e);
            throw new RuntimeException("Failed to deduct points: " + e.getMessage());
        }
    }

    public Map<String, Object> getVoucherDetails(String voucherCode) {
        log.info("Fetching voucher details for code: {}", voucherCode);

        Map<String, Object> voucherData = new HashMap<>();
        voucherData.put("voucherCode", voucherCode);

        Map<String, Object> variables = new HashMap<>();
        variables.put("data", voucherData);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("query", "plumProAPI.query.getVoucherDetails");
        requestBody.put("tag", "plumProAPI");
        requestBody.put("variables", variables);

        try {
            return getWebClient()
                    .post()
                    .uri("/oauth/api")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.error("Error fetching voucher details", e);
            throw new RuntimeException("Failed to fetch voucher details: " + e.getMessage());
        }
    }

    public Map<String, Object> getTransactionHistory(String userId) {
        log.info("Fetching transaction history for user: {}", userId);

        Map<String, Object> userData = new HashMap<>();
        userData.put("userId", userId);

        Map<String, Object> variables = new HashMap<>();
        variables.put("data", userData);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("query", "plumProAPI.query.getTransactionHistory");
        requestBody.put("tag", "plumProAPI");
        requestBody.put("variables", variables);

        try {
            return getWebClient()
                    .post()
                    .uri("/oauth/api")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.error("Error fetching transaction history", e);
            throw new RuntimeException("Failed to fetch transaction history: " + e.getMessage());
        }
    }
}
```

### Step 10: Controller Layer

#### RewardController.java
**Location**: `backend/src/main/java/com/reward/platform/controller/RewardController.java`

```java
package com.reward.platform.controller;

import com.reward.platform.model.*;
import com.reward.platform.service.XoxodayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/rewards")
@RequiredArgsConstructor
@Slf4j
public class RewardController {

    private final XoxodayService xoxodayService;

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("Service is running", "OK"));
    }

    @GetMapping("/vouchers/catalog")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getVoucherCatalog() {
        try {
            Map<String, Object> catalog = xoxodayService.getVoucherCatalog();
            return ResponseEntity.ok(ApiResponse.success(catalog, "Voucher catalog fetched successfully"));
        } catch (Exception e) {
            log.error("Error fetching voucher catalog", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to fetch voucher catalog: " + e.getMessage(), "VOUCHER_001"));
        }
    }

    @PostMapping("/vouchers/redeem")
    public ResponseEntity<ApiResponse<Map<String, Object>>> redeemVoucher(@Valid @RequestBody VoucherRequest request) {
        try {
            Map<String, Object> result = xoxodayService.redeemVoucher(request);
            return ResponseEntity.ok(ApiResponse.success(result, "Voucher redeemed successfully"));
        } catch (Exception e) {
            log.error("Error redeeming voucher", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to redeem voucher: " + e.getMessage(), "VOUCHER_002"));
        }
    }

    @GetMapping("/vouchers/{voucherCode}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getVoucherDetails(@PathVariable String voucherCode) {
        try {
            Map<String, Object> details = xoxodayService.getVoucherDetails(voucherCode);
            return ResponseEntity.ok(ApiResponse.success(details, "Voucher details fetched successfully"));
        } catch (Exception e) {
            log.error("Error fetching voucher details", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to fetch voucher details: " + e.getMessage(), "VOUCHER_003"));
        }
    }

    @GetMapping("/users/{userId}/balance")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserBalance(@PathVariable String userId) {
        try {
            Map<String, Object> balance = xoxodayService.getUserBalance(userId);
            return ResponseEntity.ok(ApiResponse.success(balance, "User balance fetched successfully"));
        } catch (Exception e) {
            log.error("Error fetching user balance", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to fetch user balance: " + e.getMessage(), "USER_001"));
        }
    }

    @PostMapping("/points/issue")
    public ResponseEntity<ApiResponse<Map<String, Object>>> issuePoints(
            @RequestParam String userId,
            @RequestParam Integer points,
            @RequestParam(required = false, defaultValue = "Points issued") String description) {
        try {
            Map<String, Object> result = xoxodayService.issuePoints(userId, points, description);
            return ResponseEntity.ok(ApiResponse.success(result, "Points issued successfully"));
        } catch (Exception e) {
            log.error("Error issuing points", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to issue points: " + e.getMessage(), "POINTS_001"));
        }
    }

    @PostMapping("/points/deduct")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deductPoints(@Valid @RequestBody RedeemPointsRequest request) {
        try {
            Map<String, Object> result = xoxodayService.deductPoints(request);
            return ResponseEntity.ok(ApiResponse.success(result, "Points deducted successfully"));
        } catch (Exception e) {
            log.error("Error deducting points", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to deduct points: " + e.getMessage(), "POINTS_002"));
        }
    }

    @GetMapping("/users/{userId}/transactions")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTransactionHistory(@PathVariable String userId) {
        try {
            Map<String, Object> transactions = xoxodayService.getTransactionHistory(userId);
            return ResponseEntity.ok(ApiResponse.success(transactions, "Transaction history fetched successfully"));
        } catch (Exception e) {
            log.error("Error fetching transaction history", e);
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to fetch transaction history: " + e.getMessage(), "TRANS_001"));
        }
    }
}
```

---

## Part 3: Frontend Implementation

### Step 11: Login Page (login.html)

**Location**: `frontend/login.html`

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Rewardly Admin Portal</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 20px;
        }

        .login-container {
            background: white;
            border-radius: 20px;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
            width: 100%;
            max-width: 400px;
            padding: 40px;
        }

        .login-header {
            text-align: center;
            margin-bottom: 30px;
        }

        .login-header h1 {
            font-size: 2em;
            color: #333;
            margin-bottom: 10px;
        }

        .login-header p {
            color: #666;
            font-size: 1em;
        }

        .form-group {
            margin-bottom: 20px;
        }

        .form-group label {
            display: block;
            margin-bottom: 8px;
            color: #555;
            font-weight: 500;
        }

        .form-group input {
            width: 100%;
            padding: 12px 15px;
            border: 2px solid #e9ecef;
            border-radius: 8px;
            font-size: 14px;
            transition: border-color 0.3s;
        }

        .form-group input:focus {
            outline: none;
            border-color: #667eea;
        }

        .btn {
            width: 100%;
            padding: 12px 30px;
            border: none;
            border-radius: 8px;
            font-size: 14px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s;
        }

        .btn-primary {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
        }

        .btn-primary:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
        }

        .btn-primary:disabled {
            opacity: 0.6;
            cursor: not-allowed;
            transform: none;
        }

        .alert {
            padding: 12px 15px;
            border-radius: 8px;
            margin-bottom: 20px;
            display: none;
        }

        .alert.show {
            display: block;
        }

        .alert-error {
            background: #f8d7da;
            border: 1px solid #f5c6cb;
            color: #721c24;
        }

        .alert-success {
            background: #d4edda;
            border: 1px solid #c3e6cb;
            color: #155724;
        }

        .loading {
            display: inline-block;
            width: 16px;
            height: 16px;
            border: 2px solid #f3f3f3;
            border-top: 2px solid #667eea;
            border-radius: 50%;
            animation: spin 1s linear infinite;
            margin-left: 10px;
            vertical-align: middle;
        }

        @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }

        .icon {
            font-size: 3em;
            margin-bottom: 10px;
        }
    </style>
</head>
<body>
    <div class="login-container">
        <div class="login-header">
            <div class="icon">🎁</div>
            <h1>Rewardly</h1>
            <p>Admin Portal Login</p>
        </div>

        <div id="alert" class="alert"></div>

        <form id="loginForm" onsubmit="handleLogin(event)">
            <div class="form-group">
                <label for="username">Username</label>
                <input type="text" id="username" name="username" placeholder="Enter your username" required>
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" placeholder="Enter your password" required>
            </div>

            <button type="submit" class="btn btn-primary" id="loginBtn">
                Sign In
            </button>
        </form>
    </div>

    <script>
        const API_BASE_URL = 'http://localhost:8080/api/auth';

        // Check if already logged in
        window.addEventListener('load', () => {
            const token = localStorage.getItem('jwt_token');
            if (token) {
                validateAndRedirect(token);
            }
            console.log('Login page loaded. API URL:', API_BASE_URL);
        });

        function showAlert(message, type) {
            const alert = document.getElementById('alert');
            alert.textContent = message;
            alert.className = `alert alert-${type} show`;

            setTimeout(() => {
                alert.classList.remove('show');
            }, 5000);
        }

        async function validateAndRedirect(token) {
            try {
                const response = await fetch(`${API_BASE_URL}/validate`, {
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                });

                if (response.ok) {
                    window.location.href = 'index.html';
                } else {
                    localStorage.removeItem('jwt_token');
                }
            } catch (error) {
                console.error('Validation error:', error);
                localStorage.removeItem('jwt_token');
            }
        }

        async function handleLogin(event) {
            event.preventDefault();

            const loginBtn = document.getElementById('loginBtn');
            const username = document.getElementById('username').value;
            const password = document.getElementById('password').value;

            console.log('Login attempt:', { username });

            loginBtn.disabled = true;
            loginBtn.innerHTML = 'Signing In<span class="loading"></span>';

            try {
                console.log('Sending request to:', `${API_BASE_URL}/login`);
                const response = await fetch(`${API_BASE_URL}/login`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({ username, password })
                });

                console.log('Response status:', response.status);
                const data = await response.json();
                console.log('Response data:', data);

                if (response.ok && data.success) {
                    console.log('Login successful, storing token');
                    localStorage.setItem('jwt_token', data.data.token);
                    localStorage.setItem('username', data.data.username);
                    showAlert('Login successful! Redirecting...', 'success');

                    setTimeout(() => {
                        window.location.href = 'index.html';
                    }, 1000);
                } else {
                    console.error('Login failed:', data);
                    showAlert(data.message || 'Invalid credentials', 'error');
                    loginBtn.disabled = false;
                    loginBtn.textContent = 'Sign In';
                }
            } catch (error) {
                console.error('Login error details:', error);
                showAlert('Connection error. Is the backend running on http://localhost:8080?', 'error');
                loginBtn.disabled = false;
                loginBtn.textContent = 'Sign In';
            }
        }
    </script>
</body>
</html>
```

### Step 12: Main UI (index.html)

**Location**: `frontend/index.html`

Due to character limits, I'll create a separate continuation for the frontend files. This is a comprehensive guide - would you like me to continue with the remaining frontend files (index.html, styles.css, script.js) and utility scripts?
