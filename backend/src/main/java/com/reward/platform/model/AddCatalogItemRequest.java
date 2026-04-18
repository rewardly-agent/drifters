package com.reward.platform.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddCatalogItemRequest {
    @NotBlank private String productId;
    @NotBlank private String productName;
    @Min(1)  private int denomination;
    @NotBlank private String currency;
    private String category;
    private String description;
    private String imageUrl;
}
