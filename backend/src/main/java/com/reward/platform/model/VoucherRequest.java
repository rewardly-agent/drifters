package com.reward.platform.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VoucherRequest {
    @NotBlank(message = "Product ID is required")
    private String productId;

    @NotNull(message = "Value is required")
    @Min(value = 1, message = "Value must be at least 1")
    private Integer value;

    @NotBlank(message = "Currency is required")
    private String currency;

    @NotBlank(message = "User email is required")
    private String userEmail;
}
