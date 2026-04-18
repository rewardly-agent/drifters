package com.reward.platform.entity;

import com.reward.platform.enums.TransactionType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "point_transactions", indexes = {
        @Index(name = "idx_pt_user_id", columnList = "user_id")
})
@Data
@NoArgsConstructor
public class PointTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false)
    private int points;

    private String description;

    @Column(name = "reference_id")
    private String referenceId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public PointTransaction(String userId, TransactionType type, int points, String description, String referenceId) {
        this.userId = userId;
        this.type = type;
        this.points = points;
        this.description = description;
        this.referenceId = referenceId;
    }
}
