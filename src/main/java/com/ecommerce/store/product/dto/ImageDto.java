package com.ecommerce.store.product.dto;

import jakarta.validation.constraints.NotBlank;

public record ImageDto(@NotBlank String url, String altText) {}
