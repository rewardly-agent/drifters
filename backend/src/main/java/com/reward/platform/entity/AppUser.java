package com.reward.platform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "app_users")
@Data
@NoArgsConstructor
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", unique = true, nullable = false)
    private String externalId;

    @Column(unique = true)
    private String email;

    @Column(name = "available_points", nullable = false)
    private int availablePoints = 0;

    @Column(name = "redeemed_points", nullable = false)
    private int redeemedPoints = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public AppUser(String externalId, String email) {
        this.externalId = externalId;
        this.email = email;
    }

    public int getTotalPoints() {
        return availablePoints + redeemedPoints;
    }
}
