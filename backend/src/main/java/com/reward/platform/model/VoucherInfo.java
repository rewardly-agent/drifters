package com.reward.platform.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VoucherInfo {
    private String voucherCode;
    private String productName;
    private Integer value;
    private String currency;
    private String expiryDate;
    private String status;
}
