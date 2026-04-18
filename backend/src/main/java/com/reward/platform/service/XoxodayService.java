package com.reward.platform.service;

import com.reward.platform.config.XoxodayConfig;
import com.reward.platform.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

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
        if (xoxodayConfig.getAccessToken() != null && !xoxodayConfig.getAccessToken().isEmpty()) {
            log.info("Using pre-configured access token");
            return xoxodayConfig.getAccessToken();
        }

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

                Object expiresIn = response.get("expires_in");
                long expirySeconds = expiresIn != null ? Long.parseLong(expiresIn.toString()) : 1296000;
                tokenExpiryTime = System.currentTimeMillis() + (expirySeconds * 1000) - 60000;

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
