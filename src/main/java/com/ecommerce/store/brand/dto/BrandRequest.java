package com.ecommerce.store.brand.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BrandRequest(@NotBlank @Size(max = 150) String name, @Size(max = 200) String slug,
                           String logoUrl, Boolean active) {}
