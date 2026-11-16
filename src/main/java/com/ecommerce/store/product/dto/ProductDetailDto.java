package com.ecommerce.store.product.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ProductDetailDto(Long id, String name, String slug, String sku, String shortDescription,
                               String description, BigDecimal price, BigDecimal salePrice,
                               BigDecimal currentPrice, Integer discountPercent, boolean inStock,
                               int stockQuantity, BigDecimal averageRating, int reviewCount,
                               boolean newArrival, boolean featured, boolean active, String warranty,
                               Long categoryId, String categoryName, String categorySlug,
                               String parentCategoryName, String parentCategorySlug,
                               Long brandId, String brandName, List<ImageDto> images,
                               Map<String, String> specifications, String seoTitle,
                               String seoDescription, Instant createdAt) {}
