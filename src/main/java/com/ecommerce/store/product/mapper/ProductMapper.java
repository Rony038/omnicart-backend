package com.ecommerce.store.product.mapper;

import com.ecommerce.store.brand.entity.Brand;
import com.ecommerce.store.category.entity.Category;
import com.ecommerce.store.config.AppProperties;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import com.ecommerce.store.product.dto.ImageDto;
import com.ecommerce.store.product.dto.ProductDetailDto;
import com.ecommerce.store.product.dto.ProductSummaryDto;
import com.ecommerce.store.product.entity.Product;
import com.ecommerce.store.product.entity.ProductImage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Call only inside a transaction (lazy relations are read). */
@Component
@RequiredArgsConstructor
public class ProductMapper {

    private final AppProperties props;

    public ProductSummaryDto toSummary(Product p) {
        List<ProductImage> imgs = p.getImages();
        return new ProductSummaryDto(p.getId(), p.getName(), p.getSlug(), p.getPrice(), p.getSalePrice(),
                p.getCurrentPrice(), discountPercent(p),
                imgs.isEmpty() ? null : imgs.get(0).getUrl(),
                imgs.size() > 1 ? imgs.get(1).getUrl() : null,
                p.getStockQuantity() > 0, p.getStockQuantity(), p.getAverageRating(), p.getReviewCount(),
                isNew(p), p.isFeatured(), p.isActive(),
                p.getCategory().getName(), p.getCategory().getSlug(),
                p.getBrand() == null ? null : p.getBrand().getName());
    }

    public ProductDetailDto toDetail(Product p) {
        Category c = p.getCategory();
        Category parent = c.getParent();
        Brand b = p.getBrand();
        return new ProductDetailDto(p.getId(), p.getName(), p.getSlug(), p.getSku(), p.getShortDescription(),
                p.getDescription(), p.getPrice(), p.getSalePrice(), p.getCurrentPrice(), discountPercent(p),
                p.getStockQuantity() > 0, p.getStockQuantity(), p.getAverageRating(), p.getReviewCount(),
                isNew(p), p.isFeatured(), p.isActive(), p.getWarranty(),
                c.getId(), c.getName(), c.getSlug(),
                parent == null ? null : parent.getName(), parent == null ? null : parent.getSlug(),
                b == null ? null : b.getId(), b == null ? null : b.getName(),
                p.getImages().stream().map(i -> new ImageDto(i.getUrl(), i.getAltText())).toList(),
                new java.util.LinkedHashMap<>(p.getSpecifications()),
                p.getSeoTitle(), p.getSeoDescription(), p.getCreatedAt());
    }

    private Integer discountPercent(Product p) {
        if (p.getSalePrice() == null || p.getPrice().signum() <= 0) return null;
        return p.getPrice().subtract(p.getSalePrice()).multiply(BigDecimal.valueOf(100))
                .divide(p.getPrice(), 0, RoundingMode.HALF_UP).intValue();
    }

    private boolean isNew(Product p) {
        return p.getCreatedAt() != null
                && p.getCreatedAt().isAfter(Instant.now().minus(Duration.ofDays(props.store().newProductDays())));
    }
}
