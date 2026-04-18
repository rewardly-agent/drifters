package com.reward.platform.repository;

import com.reward.platform.entity.VoucherCatalogItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VoucherCatalogItemRepository extends JpaRepository<VoucherCatalogItem, Long> {
    List<VoucherCatalogItem> findByActiveTrue();
    Optional<VoucherCatalogItem> findByProductId(String productId);
}
