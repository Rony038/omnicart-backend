package com.ecommerce.store.product.entity;

import com.ecommerce.store.brand.entity.Brand;
import com.ecommerce.store.category.entity.Category;
import com.ecommerce.store.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "products", indexes = {
        @Index(name = "idx_products_category", columnList = "category_id"),
        @Index(name = "idx_products_active", columnList = "active")
})
@Getter
@Setter
public class Product extends BaseEntity {

    @Column(nullable = false, length = 255)
    private String name;

    @Column(nullable = false, unique = true, length = 300)
    private String slug;

    @Column(unique = true, length = 100)
    private String sku;

    @Column(length = 1000)
    private String shortDescription;

    @Column(columnDefinition = "TEXT")
    private String description;

    /** Regular (original) price. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    /** Discounted price. Null when the product is not on offer. */
    @Column(precision = 12, scale = 2)
    private BigDecimal salePrice;

    /** The price a customer actually pays (salePrice if set, otherwise price). Kept in sync automatically. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal currentPrice;

    @Column(nullable = false)
    private int stockQuantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id")
    private Brand brand;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private boolean featured;

    @Column(nullable = false)
    private int soldCount;

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal averageRating = BigDecimal.ZERO;

    @Column(nullable = false)
    private int reviewCount;

    private String warranty;

    private String seoTitle;

    @Column(length = 500)
    private String seoDescription;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    @BatchSize(size = 50)
    private List<ProductImage> images = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "product_specifications", joinColumns = @JoinColumn(name = "product_id"))
    @MapKeyColumn(name = "spec_key", length = 150)
    @Column(name = "spec_value", length = 1000)
    private Map<String, String> specifications = new LinkedHashMap<>();

    @PrePersist
    @PreUpdate
    void syncCurrentPrice() {
        if (salePrice != null && salePrice.compareTo(price) >= 0) {
            salePrice = null;
        }
        currentPrice = salePrice != null ? salePrice : price;
    }
}
