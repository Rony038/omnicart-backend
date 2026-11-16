package com.ecommerce.store.banner.entity;

import com.ecommerce.store.banner.enums.BannerPosition;
import com.ecommerce.store.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "banners")
@Getter
@Setter
public class Banner extends BaseEntity {

    private String title;
    private String subtitle;

    @Column(nullable = false, length = 500)
    private String imageUrl;

    @Column(length = 500)
    private String mobileImageUrl;

    @Column(length = 500)
    private String linkUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BannerPosition position = BannerPosition.HERO;

    @Column(nullable = false)
    private int sortOrder;

    @Column(nullable = false)
    private boolean active = true;
}
