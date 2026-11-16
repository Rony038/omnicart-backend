package com.ecommerce.store.product.repository;

import com.ecommerce.store.product.dto.ProductQuery;
import com.ecommerce.store.product.entity.Product;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

public final class ProductSpecs {

    private ProductSpecs() {}

    public static Specification<Product> of(ProductQuery f) {
        return (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (f.active() != null) ps.add(cb.equal(root.get("active"), f.active()));
            if (f.categoryIds() != null && !f.categoryIds().isEmpty()) {
                ps.add(root.get("category").get("id").in(f.categoryIds()));
            }
            if (f.brandId() != null) ps.add(cb.equal(root.get("brand").get("id"), f.brandId()));
            if (f.minPrice() != null) ps.add(cb.greaterThanOrEqualTo(root.get("currentPrice"), f.minPrice()));
            if (f.maxPrice() != null) ps.add(cb.lessThanOrEqualTo(root.get("currentPrice"), f.maxPrice()));
            if (f.inStock() != null) {
                ps.add(f.inStock() ? cb.greaterThan(root.get("stockQuantity"), 0)
                                   : cb.lessThanOrEqualTo(root.get("stockQuantity"), 0));
            }
            if (f.q() != null && !f.q().isBlank()) {
                String like = "%" + f.q().trim().toLowerCase() + "%";
                ps.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(cb.coalesce(root.<String>get("sku"), "")), like)));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };
    }

    public static Sort sort(String key) {
        String k = key == null ? "" : key;
        return switch (k) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "currentPrice").and(Sort.by("id"));
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "currentPrice").and(Sort.by("id"));
            case "popular" -> Sort.by(Sort.Direction.DESC, "soldCount").and(Sort.by("id"));
            case "name" -> Sort.by(Sort.Direction.ASC, "name");
            default -> Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by("id"));
        };
    }
}
