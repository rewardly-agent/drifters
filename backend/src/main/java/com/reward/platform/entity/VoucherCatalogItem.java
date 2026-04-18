package com.reward.platform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "voucher_catalog")
@Data
@NoArgsConstructor
public class VoucherCatalogItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", unique = true, nullable = false)
    private String productId;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(nullable = false)
    private int denomination;

    @Column(nullable = false, length = 10)
    private String currency;

    private String category;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public VoucherCatalogItem(String productId, String productName, int denomination,
                               String currency, String category, String description) {
        this.productId = productId;
        this.productName = productName;
        this.denomination = denomination;
        this.currency = currency;
        this.category = category;
        this.description = description;
    }
}
