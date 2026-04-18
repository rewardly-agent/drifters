package com.reward.platform.service;

import com.reward.platform.config.XoxodayConfig;
import com.reward.platform.model.RedeemPointsRequest;
import com.reward.platform.model.VoucherRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Facade that routes all reward operations to either:
 *   - XoxodayService  when xoxoday.api.enabled=true
 *   - InternalRewardService  when xoxoday.api.enabled=false
 *
 * The flag is read per-call, so it can be changed and restarted without code changes.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class RewardService {

    private final XoxodayConfig xoxodayConfig;
    private final XoxodayService xoxodayService;
    private final InternalRewardService internalService;

    public Map<String, Object> getVoucherCatalog() {
        if (xoxodayConfig.isEnabled()) {
            log.debug("Routing getVoucherCatalog -> Xoxoday");
            return xoxodayService.getVoucherCatalog();
        }
        return internalService.getVoucherCatalog();
    }

    public Map<String, Object> getUserBalance(String userId) {
        if (xoxodayConfig.isEnabled()) {
            log.debug("Routing getUserBalance -> Xoxoday");
            return xoxodayService.getUserBalance(userId);
        }
        return internalService.getUserBalance(userId);
    }

    public Map<String, Object> issuePoints(String userId, Integer points, String description) {
        if (xoxodayConfig.isEnabled()) {
            log.debug("Routing issuePoints -> Xoxoday");
            return xoxodayService.issuePoints(userId, points, description);
        }
        return internalService.issuePoints(userId, points, description);
    }

    public Map<String, Object> deductPoints(RedeemPointsRequest request) {
        if (xoxodayConfig.isEnabled()) {
            log.debug("Routing deductPoints -> Xoxoday");
            return xoxodayService.deductPoints(request);
        }
        return internalService.deductPoints(request);
    }

    public Map<String, Object> redeemVoucher(VoucherRequest request) {
        if (xoxodayConfig.isEnabled()) {
            log.debug("Routing redeemVoucher -> Xoxoday");
            return xoxodayService.redeemVoucher(request);
        }
        return internalService.redeemVoucher(request);
    }

    public Map<String, Object> getVoucherDetails(String voucherCode) {
        if (xoxodayConfig.isEnabled()) {
            log.debug("Routing getVoucherDetails -> Xoxoday");
            return xoxodayService.getVoucherDetails(voucherCode);
        }
        return internalService.getVoucherDetails(voucherCode);
    }

    public Map<String, Object> getTransactionHistory(String userId) {
        if (xoxodayConfig.isEnabled()) {
            log.debug("Routing getTransactionHistory -> Xoxoday");
            return xoxodayService.getTransactionHistory(userId);
        }
        return internalService.getTransactionHistory(userId);
    }

    public boolean isXoxodayEnabled() {
        return xoxodayConfig.isEnabled();
    }
}
