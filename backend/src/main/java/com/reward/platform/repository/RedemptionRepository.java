package com.reward.platform.repository;

import com.reward.platform.entity.Redemption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RedemptionRepository extends JpaRepository<Redemption, Long> {
    List<Redemption> findByUserIdOrderByCreatedAtDesc(String userId);
    Optional<Redemption> findByVoucherCode(String voucherCode);
}
