package com.ecommerce.store.banner.dto;

import com.ecommerce.store.banner.entity.Banner;
import com.ecommerce.store.banner.enums.BannerPosition;

public record BannerDto(Long id, String title, String subtitle, String imageUrl, String mobileImageUrl,
                        String linkUrl, BannerPosition position, int sortOrder, boolean active) {
    public static BannerDto from(Banner b) {
        return new BannerDto(b.getId(), b.getTitle(), b.getSubtitle(), b.getImageUrl(), b.getMobileImageUrl(),
                b.getLinkUrl(), b.getPosition(), b.getSortOrder(), b.isActive());
    }
}