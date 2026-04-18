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
