package com.ecommerce.store.product.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ProductRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 300) String slug,
        @Size(max = 100) String sku,
        @Size(max = 1000) String shortDescription,
        String description,
        @NotNull @DecimalMin("0.0") BigDecimal price,
        @DecimalMin("0.0") BigDecimal salePrice,
        @Min(0) Integer stockQuantity,
        @NotNull Long categoryId,
        Long brandId,
        Boolean active,
        Boolean featured,
        @Size(max = 255) String warranty,
        @Valid List<ImageDto> images,
        Map<String, String> specifications,
        @Size(max = 255) String seoTitle,
        @Size(max = 500) String seoDescription) {}
