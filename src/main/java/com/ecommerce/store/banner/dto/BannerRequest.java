package com.ecommerce.store.banner.dto;

import com.ecommerce.store.banner.enums.BannerPosition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BannerRequest(@Size(max = 255) String title, @Size(max = 255) String subtitle,
                            @NotBlank String imageUrl, String mobileImageUrl, String linkUrl,
                            @NotNull BannerPosition position, Integer sortOrder, Boolean active) {}

