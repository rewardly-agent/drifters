package com.reward.platform.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserBalance {
    private String userId;
    private Integer totalPoints;
    private Integer availablePoints;
    private Integer redeemedPoints;
    private String currency;
}
