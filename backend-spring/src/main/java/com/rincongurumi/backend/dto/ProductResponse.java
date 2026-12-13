package com.rincongurumi.backend.dto;

import com.rincongurumi.backend.entity.Product;
import com.rincongurumi.backend.enums.SaleMode;

import java.time.LocalDateTime;
import java.util.List;

public record ProductResponse(
        Long id,
        String name,
        String slug,
        List<String> tags,
        String description,
        Integer priceCLP,
        SaleMode saleMode,
        Integer stockQuantity,
        Boolean allowBackorder,
        Integer heightCm,
        String boxPresetCode,
        String imageUrl,
        Boolean active,
        LocalDateTime createdAt
) {
    public static ProductResponse fromEntity(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getTags(),
                product.getDescription(),
                product.getPriceCLP(),
                product.getSaleMode(),
                product.getStockQuantity(),
                product.getAllowBackorder(),
                product.getHeightCm(),
                product.getBoxPreset() != null ? product.getBoxPreset().getCode() : null,
                product.getImageUrl(),
                product.getActive(),
                product.getCreatedAt()
        );
    }
}
