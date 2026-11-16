package com.ecommerce.store.page.entity;

import com.ecommerce.store.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** Simple content pages such as Privacy Policy and Return & Refund. */
@Entity
@Table(name = "static_pages")
@Getter
@Setter
public class StaticPage extends BaseEntity {

    @Column(nullable = false, unique = true, length = 150)
    private String slug;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private boolean published = true;
}
