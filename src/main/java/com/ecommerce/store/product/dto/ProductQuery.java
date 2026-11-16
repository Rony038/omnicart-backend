package com.ecommerce.store.product.dto;

import java.math.BigDecimal;

/** Filters shared by the public shop and the admin product list. */
public record ProductQuery(String q, java.util.Collection<Long> categoryIds, Long brandId,
                           BigDecimal minPrice, BigDecimal maxPrice, Boolean active,
                           Boolean inStock, String sort, int page, int size) {}
