package com.reward.platform.service;

import com.reward.platform.entity.AppUser;
import com.reward.platform.entity.PointTransaction;
import com.reward.platform.entity.Redemption;
import com.reward.platform.entity.VoucherCatalogItem;
import com.reward.platform.enums.RedemptionStatus;
import com.reward.platform.enums.TransactionType;
import com.reward.platform.model.RedeemPointsRequest;
import com.reward.platform.model.VoucherRequest;
import com.reward.platform.repository.AppUserRepository;
import com.reward.platform.repository.PointTransactionRepository;
import com.reward.platform.repository.RedemptionRepository;
import com.reward.platform.repository.VoucherCatalogItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class InternalRewardService {

    private final AppUserRepository userRepository;
    private final PointTransactionRepository transactionRepository;
    private final VoucherCatalogItemRepository catalogRepository;
    private final RedemptionRepository redemptionRepository;

    public Map<String, Object> getVoucherCatalog() {
        log.info("[Internal] Fetching voucher catalog from DB");
        List<VoucherCatalogItem> items = catalogRepository.findByActiveTrue();
        List<Map<String, Object>> products = items.stream()
                .map(this::catalogItemToMap)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("products", products);
        result.put("total", products.size());
        result.put("source", "internal");
        return result;
    }

    public Map<String, Object> getUserBalance(String userId) {
        log.info("[Internal] Fetching balance for user: {}", userId);
        AppUser user = getOrCreateUser(userId, null);

        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getExternalId());
        result.put("availablePoints", user.getAvailablePoints());
        result.put("redeemedPoints", user.getRedeemedPoints());
        result.put("totalPoints", user.getTotalPoints());
        result.put("currency", "POINTS");
        result.put("source", "internal");
        return result;
    }

    @Transactional
    public Map<String, Object> issuePoints(String userId, Integer points, String description) {
        log.info("[Internal] Issuing {} points to user: {}", points, userId);
        AppUser user = getOrCreateUser(userId, null);
        user.setAvailablePoints(user.getAvailablePoints() + points);
        userRepository.save(user);

        String refId = UUID.randomUUID().toString();
        transactionRepository.save(new PointTransaction(userId, TransactionType.ISSUE, points, description, refId));

        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("pointsIssued", points);
        result.put("newBalance", user.getAvailablePoints());
        result.put("transactionId", refId);
        result.put("source", "internal");
        return result;
    }

    @Transactional
    public Map<String, Object> deductPoints(RedeemPointsRequest request) {
        log.info("[Internal] Deducting {} points from user: {}", request.getPoints(), request.getUserId());
        AppUser user = getOrCreateUser(request.getUserId(), request.getEmail());

        if (user.getAvailablePoints() < request.getPoints()) {
            throw new RuntimeException("Insufficient points. Available: " + user.getAvailablePoints()
                    + ", Requested: " + request.getPoints());
        }

        user.setAvailablePoints(user.getAvailablePoints() - request.getPoints());
        user.setRedeemedPoints(user.getRedeemedPoints() + request.getPoints());
        userRepository.save(user);

        String refId = UUID.randomUUID().toString();
        transactionRepository.save(new PointTransaction(
                request.getUserId(), TransactionType.DEDUCT, request.getPoints(),
                "Deducted for voucher: " + request.getVoucherCode(), refId));

        Map<String, Object> result = new HashMap<>();
        result.put("userId", request.getUserId());
        result.put("pointsDeducted", request.getPoints());
        result.put("newBalance", user.getAvailablePoints());
        result.put("voucherCode", request.getVoucherCode());
        result.put("transactionId", refId);
        result.put("source", "internal");
        return result;
    }

    @Transactional
    public Map<String, Object> redeemVoucher(VoucherRequest request) {
        log.info("[Internal] Redeeming voucher for product: {}", request.getProductId());

        VoucherCatalogItem product = catalogRepository.findByProductId(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found: " + request.getProductId()));

        AppUser user = getOrCreateUser(request.getUserEmail(), request.getUserEmail());
        int cost = request.getValue() != null ? request.getValue() : product.getDenomination();

        if (user.getAvailablePoints() < cost) {
            throw new RuntimeException("Insufficient points. Available: " + user.getAvailablePoints()
                    + ", Required: " + cost);
        }

        user.setAvailablePoints(user.getAvailablePoints() - cost);
        user.setRedeemedPoints(user.getRedeemedPoints() + cost);
        userRepository.save(user);

        String voucherCode = "RWD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();

        Redemption redemption = new Redemption();
        redemption.setUserId(request.getUserEmail());
        redemption.setProductId(product.getProductId());
        redemption.setProductName(product.getProductName());
        redemption.setVoucherCode(voucherCode);
        redemption.setPointsUsed(cost);
        redemption.setStatus(RedemptionStatus.COMPLETED);
        redemption.setEmail(request.getUserEmail());
        redemptionRepository.save(redemption);

        transactionRepository.save(new PointTransaction(
                request.getUserEmail(), TransactionType.REDEEM, cost,
                "Redeemed: " + product.getProductName(), voucherCode));

        Map<String, Object> result = new HashMap<>();
        result.put("voucherCode", voucherCode);
        result.put("productName", product.getProductName());
        result.put("denomination", cost);
        result.put("currency", product.getCurrency());
        result.put("status", "COMPLETED");
        result.put("email", request.getUserEmail());
        result.put("remainingPoints", user.getAvailablePoints());
        result.put("source", "internal");
        return result;
    }

    public Map<String, Object> getVoucherDetails(String voucherCode) {
        log.info("[Internal] Fetching voucher details for code: {}", voucherCode);
        Redemption redemption = redemptionRepository.findByVoucherCode(voucherCode)
                .orElseThrow(() -> new RuntimeException("Voucher not found: " + voucherCode));

        Map<String, Object> result = new HashMap<>();
        result.put("voucherCode", redemption.getVoucherCode());
        result.put("productName", redemption.getProductName());
        result.put("productId", redemption.getProductId());
        result.put("pointsUsed", redemption.getPointsUsed());
        result.put("status", redemption.getStatus().name());
        result.put("email", redemption.getEmail());
        result.put("createdAt", redemption.getCreatedAt() != null ? redemption.getCreatedAt().toString() : null);
        result.put("source", "internal");
        return result;
    }

    public Map<String, Object> getTransactionHistory(String userId) {
        log.info("[Internal] Fetching transaction history for user: {}", userId);
        List<PointTransaction> txns = transactionRepository.findByUserIdOrderByCreatedAtDesc(userId);

        List<Map<String, Object>> txnMaps = txns.stream().map(t -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", t.getId());
            m.put("type", t.getType().name());
            m.put("points", t.getPoints());
            m.put("description", t.getDescription());
            m.put("referenceId", t.getReferenceId());
            m.put("createdAt", t.getCreatedAt() != null ? t.getCreatedAt().toString() : null);
            return m;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("transactions", txnMaps);
        result.put("total", txnMaps.size());
        result.put("source", "internal");
        return result;
    }

    private AppUser getOrCreateUser(String externalId, String email) {
        return userRepository.findByExternalId(externalId).orElseGet(() -> {
            log.info("[Internal] Auto-creating user record for externalId: {}", externalId);
            return userRepository.save(new AppUser(externalId, email));
        });
    }

    private Map<String, Object> catalogItemToMap(VoucherCatalogItem item) {
        Map<String, Object> m = new HashMap<>();
        m.put("productId", item.getProductId());
        m.put("productName", item.getProductName());
        m.put("denomination", item.getDenomination());
        m.put("currency", item.getCurrency());
        m.put("category", item.getCategory());
        m.put("description", item.getDescription());
        m.put("imageUrl", item.getImageUrl());
        return m;
    }
}
