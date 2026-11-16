package com.ecommerce.store.product.dto;

import java.math.BigDecimal;

public record ProductSummaryDto(Long id, String name, String slug, BigDecimal price, BigDecimal salePrice,
                                BigDecimal currentPrice, Integer discountPercent, String imageUrl,
                                String hoverImageUrl, boolean inStock, int stockQuantity,
                                BigDecimal averageRating, int reviewCount, boolean newArrival,
                                boolean featured, boolean active, String categoryName,
                                String categorySlug, String brandName) {}
