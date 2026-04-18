package com.reward.platform.controller;

import com.reward.platform.entity.AppUser;
import com.reward.platform.entity.VoucherCatalogItem;
import com.reward.platform.model.AddCatalogItemRequest;
import com.reward.platform.model.ApiResponse;
import com.reward.platform.model.CreateUserRequest;
import com.reward.platform.repository.AppUserRepository;
import com.reward.platform.repository.PointTransactionRepository;
import com.reward.platform.repository.RedemptionRepository;
import com.reward.platform.repository.VoucherCatalogItemRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final AppUserRepository userRepository;
    private final PointTransactionRepository transactionRepository;
    private final VoucherCatalogItemRepository catalogRepository;
    private final RedemptionRepository redemptionRepository;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        long totalUsers = userRepository.count();
        long totalTransactions = transactionRepository.count();
        long totalRedemptions = redemptionRepository.count();
        long activeCatalogItems = catalogRepository.findByActiveTrue().size();

        int totalPointsIssued = transactionRepository.findAll().stream()
                .filter(t -> t.getType().name().equals("ISSUE"))
                .mapToInt(t -> t.getPoints()).sum();

        int totalPointsRedeemed = transactionRepository.findAll().stream()
                .filter(t -> t.getType().name().equals("REDEEM") || t.getType().name().equals("DEDUCT"))
                .mapToInt(t -> t.getPoints()).sum();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", totalUsers);
        stats.put("totalPointsIssued", totalPointsIssued);
        stats.put("totalPointsRedeemed", totalPointsRedeemed);
        stats.put("totalRedemptions", totalRedemptions);
        stats.put("activeCatalogItems", activeCatalogItems);
        stats.put("totalTransactions", totalTransactions);

        return ResponseEntity.ok(ApiResponse.success(stats, "Stats fetched"));
    }

    // ─── Users ───────────────────────────────────────────────────────────────

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllUsers() {
        List<Map<String, Object>> users = userRepository.findAll().stream()
                .map(this::userToMap)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(users, users.size() + " users found"));
    }

    @PostMapping("/users")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createUser(@Valid @RequestBody CreateUserRequest req) {
        if (userRepository.findByExternalId(req.getExternalId()).isPresent()) {
            return ResponseEntity.status(409)
                    .body(ApiResponse.error("User already exists: " + req.getExternalId(), "USER_EXISTS"));
        }
        AppUser user = userRepository.save(new AppUser(req.getExternalId(), req.getEmail()));
        return ResponseEntity.ok(ApiResponse.success(userToMap(user), "User created"));
    }

    @GetMapping("/users/{externalId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserDetail(@PathVariable String externalId) {
        AppUser user = userRepository.findByExternalId(externalId)
                .orElseThrow(() -> new RuntimeException("User not found: " + externalId));

        List<Map<String, Object>> transactions = transactionRepository
                .findByUserIdOrderByCreatedAtDesc(externalId)
                .stream().map(t -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", t.getId());
                    m.put("type", t.getType().name());
                    m.put("points", t.getPoints());
                    m.put("description", t.getDescription());
                    m.put("referenceId", t.getReferenceId());
                    m.put("createdAt", t.getCreatedAt() != null ? t.getCreatedAt().toString() : null);
                    return m;
                }).collect(Collectors.toList());

        List<Map<String, Object>> redemptions = redemptionRepository
                .findByUserIdOrderByCreatedAtDesc(externalId)
                .stream().map(r -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", r.getId());
                    m.put("voucherCode", r.getVoucherCode());
                    m.put("productName", r.getProductName());
                    m.put("pointsUsed", r.getPointsUsed());
                    m.put("status", r.getStatus().name());
                    m.put("email", r.getEmail());
                    m.put("createdAt", r.getCreatedAt() != null ? r.getCreatedAt().toString() : null);
                    return m;
                }).collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("user", userToMap(user));
        result.put("transactions", transactions);
        result.put("redemptions", redemptions);
        return ResponseEntity.ok(ApiResponse.success(result, "User details fetched"));
    }

    // ─── Catalog ─────────────────────────────────────────────────────────────

    @GetMapping("/catalog")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllCatalog() {
        List<Map<String, Object>> items = catalogRepository.findAll().stream()
                .map(this::catalogToMap)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(items, items.size() + " catalog items found"));
    }

    @PostMapping("/catalog")
    public ResponseEntity<ApiResponse<Map<String, Object>>> addCatalogItem(@Valid @RequestBody AddCatalogItemRequest req) {
        if (catalogRepository.findByProductId(req.getProductId()).isPresent()) {
            return ResponseEntity.status(409)
                    .body(ApiResponse.error("Product ID already exists: " + req.getProductId(), "CATALOG_EXISTS"));
        }
        VoucherCatalogItem item = new VoucherCatalogItem(
                req.getProductId(), req.getProductName(), req.getDenomination(),
                req.getCurrency(), req.getCategory(), req.getDescription());
        item.setImageUrl(req.getImageUrl());
        catalogRepository.save(item);
        return ResponseEntity.ok(ApiResponse.success(catalogToMap(item), "Catalog item added"));
    }

    @PutMapping("/catalog/{productId}/toggle")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleCatalogItem(@PathVariable String productId) {
        VoucherCatalogItem item = catalogRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));
        item.setActive(!item.isActive());
        catalogRepository.save(item);
        return ResponseEntity.ok(ApiResponse.success(catalogToMap(item),
                "Item " + (item.isActive() ? "activated" : "deactivated")));
    }

    // ─── Transactions ─────────────────────────────────────────────────────────

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllTransactions(
            @RequestParam(required = false) String userId) {

        var all = userId != null && !userId.isBlank()
                ? transactionRepository.findByUserIdOrderByCreatedAtDesc(userId)
                : transactionRepository.findAll().stream()
                    .sorted(Comparator.comparing(t -> t.getCreatedAt(), Comparator.nullsLast(Comparator.reverseOrder())))
                    .collect(Collectors.toList());

        List<Map<String, Object>> result = all.stream().map(t -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", t.getId());
            m.put("userId", t.getUserId());
            m.put("type", t.getType().name());
            m.put("points", t.getPoints());
            m.put("description", t.getDescription());
            m.put("referenceId", t.getReferenceId());
            m.put("createdAt", t.getCreatedAt() != null ? t.getCreatedAt().toString() : null);
            return m;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(result, result.size() + " transactions"));
    }

    // ─── Redemptions ──────────────────────────────────────────────────────────

    @GetMapping("/redemptions")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllRedemptions(
            @RequestParam(required = false) String userId) {

        var all = userId != null && !userId.isBlank()
                ? redemptionRepository.findByUserIdOrderByCreatedAtDesc(userId)
                : redemptionRepository.findAll().stream()
                    .sorted(Comparator.comparing(r -> r.getCreatedAt(), Comparator.nullsLast(Comparator.reverseOrder())))
                    .collect(Collectors.toList());

        List<Map<String, Object>> result = all.stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("userId", r.getUserId());
            m.put("productId", r.getProductId());
            m.put("productName", r.getProductName());
            m.put("voucherCode", r.getVoucherCode());
            m.put("pointsUsed", r.getPointsUsed());
            m.put("status", r.getStatus().name());
            m.put("email", r.getEmail());
            m.put("externalOrderId", r.getExternalOrderId());
            m.put("createdAt", r.getCreatedAt() != null ? r.getCreatedAt().toString() : null);
            return m;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(result, result.size() + " redemptions"));
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private Map<String, Object> userToMap(AppUser u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("externalId", u.getExternalId());
        m.put("email", u.getEmail());
        m.put("availablePoints", u.getAvailablePoints());
        m.put("redeemedPoints", u.getRedeemedPoints());
        m.put("totalPoints", u.getTotalPoints());
        m.put("createdAt", u.getCreatedAt() != null ? u.getCreatedAt().toString() : null);
        m.put("updatedAt", u.getUpdatedAt() != null ? u.getUpdatedAt().toString() : null);
        return m;
    }

    private Map<String, Object> catalogToMap(VoucherCatalogItem i) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", i.getId());
        m.put("productId", i.getProductId());
        m.put("productName", i.getProductName());
        m.put("denomination", i.getDenomination());
        m.put("currency", i.getCurrency());
        m.put("category", i.getCategory());
        m.put("description", i.getDescription());
        m.put("imageUrl", i.getImageUrl());
        m.put("active", i.isActive());
        m.put("createdAt", i.getCreatedAt() != null ? i.getCreatedAt().toString() : null);
        return m;
    }
}
