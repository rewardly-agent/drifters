package com.reward.platform.entity;

import com.reward.platform.enums.RedemptionStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "redemptions", indexes = {
        @Index(name = "idx_red_user_id", columnList = "user_id"),
        @Index(name = "idx_red_voucher_code", columnList = "voucher_code")
})
@Data
@NoArgsConstructor
public class Redemption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "voucher_code", unique = true)
    private String voucherCode;

    @Column(name = "points_used", nullable = false)
    private int pointsUsed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RedemptionStatus status = RedemptionStatus.PENDING;

    private String email;

    @Column(name = "external_order_id")
    private String externalOrderId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
