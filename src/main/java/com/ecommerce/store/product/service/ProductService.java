package com.ecommerce.store.product.service;

import com.ecommerce.store.brand.entity.Brand;
import com.ecommerce.store.brand.repository.BrandRepository;
import com.ecommerce.store.category.repository.CategoryRepository;
import com.ecommerce.store.category.entity.Category;
import com.ecommerce.store.common.exception.BadRequestException;
import com.ecommerce.store.common.dto.PageResponse;
import com.ecommerce.store.common.exception.ResourceNotFoundException;
import com.ecommerce.store.common.util.SlugUtil;
import java.util.List;
import java.util.Map;

import com.ecommerce.store.product.dto.*;
import com.ecommerce.store.product.entity.Product;
import com.ecommerce.store.product.entity.ProductImage;
import com.ecommerce.store.product.mapper.ProductMapper;
import com.ecommerce.store.product.repository.ProductRepository;
import com.ecommerce.store.product.repository.ProductSpecs;
import com.ecommerce.store.review.repository.ReviewRepository;
import com.ecommerce.store.wishlist.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repo;
    private final CategoryRepository categories;
    private final BrandRepository brands;
    private final ReviewRepository reviews;
    private final WishlistRepository wishlist;
    private final ProductMapper mapper;

    // ---------- public ----------
    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryDto> search(ProductQuery q) {
        int size = Math.min(Math.max(q.size(), 1), 60);
        var pageable = PageRequest.of(Math.max(q.page(), 0), size, ProductSpecs.sort(q.sort()));
        return PageResponse.from(repo.findAll(ProductSpecs.of(q), pageable).map(mapper::toSummary));
    }

    @Transactional(readOnly = true)
    public ProductDetailDto getBySlug(String slug) {
        Product p = repo.findBySlug(slug).filter(Product::isActive)
                .orElseThrow(() -> ResourceNotFoundException.of("Product", slug));
        return mapper.toDetail(p);
    }

    @Transactional(readOnly = true)
    public List<ProductSummaryDto> bestOffers(int limit) {
        return repo.findByActiveTrueAndSalePriceIsNotNullOrderByUpdatedAtDesc(top(limit))
                .stream().map(mapper::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductSummaryDto> featured(int limit) {
        return repo.findByActiveTrueAndFeaturedTrueOrderByUpdatedAtDesc(top(limit))
                .stream().map(mapper::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductSummaryDto> topSelling(int limit) {
        return repo.findByActiveTrueOrderBySoldCountDescCreatedAtDesc(top(limit))
                .stream().map(mapper::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductSummaryDto> newArrivals(int limit) {
        return repo.findByActiveTrueOrderByCreatedAtDesc(top(limit))
                .stream().map(mapper::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductSummaryDto> related(String slug, int limit) {
        Product p = repo.findBySlug(slug).filter(Product::isActive)
                .orElseThrow(() -> ResourceNotFoundException.of("Product", slug));
        return repo.findByActiveTrueAndCategoryIdAndIdNotOrderByCreatedAtDesc(
                        p.getCategory().getId(), p.getId(), top(limit))
                .stream().map(mapper::toSummary).toList();
    }

    // ---------- admin ----------
    @Transactional(readOnly = true)
    public ProductDetailDto getById(Long id) {
        return mapper.toDetail(find(id));
    }

    @Transactional
    public ProductDetailDto create(ProductRequest r) {
        Product p = new Product();
        apply(p, r);
        return mapper.toDetail(repo.save(p));
    }

    @Transactional
    public ProductDetailDto update(Long id, ProductRequest r) {
        Product p = find(id);
        apply(p, r);
        return mapper.toDetail(repo.save(p));
    }

    @Transactional
    public ProductDetailDto setActive(Long id, boolean active) {
        Product p = find(id);
        p.setActive(active);
        return mapper.toDetail(repo.save(p));
    }

    @Transactional
    public ProductDetailDto setStock(Long id, int quantity) {
        if (quantity < 0) throw new BadRequestException("Stock cannot be negative");
        Product p = find(id);
        p.setStockQuantity(quantity);
        return mapper.toDetail(repo.save(p));
    }

    @Transactional
    public void delete(Long id) {
        Product p = find(id);
        reviews.deleteByProductId(id);
        wishlist.deleteByProductId(id);
        repo.delete(p);
    }

    // ---------- helpers ----------
    private Product find(Long id) {
        return repo.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Product", id));
    }

    private Pageable top(int limit) {
        return PageRequest.of(0, Math.min(Math.max(limit, 1), 40));
    }

    private void apply(Product p, ProductRequest r) {
        boolean isNew = p.getId() == null;
        Long selfId = p.getId();

        Category category = categories.findById(r.categoryId())
                .orElseThrow(() -> new BadRequestException("Category does not exist"));
        Brand brand = r.brandId() == null ? null : brands.findById(r.brandId())
                .orElseThrow(() -> new BadRequestException("Brand does not exist"));

        String sku = r.sku() == null || r.sku().isBlank() ? null : r.sku().trim();
        if (sku != null && (selfId == null ? repo.existsBySku(sku) : repo.existsBySkuAndIdNot(sku, selfId))) {
            throw new BadRequestException("SKU already in use: " + sku);
        }
        if (r.salePrice() != null && r.salePrice().compareTo(r.price()) >= 0) {
            throw new BadRequestException("Sale price must be lower than the regular price");
        }

        p.setName(r.name().trim());
        p.setSku(sku);
        p.setShortDescription(r.shortDescription());
        p.setDescription(r.description());
        p.setPrice(r.price());
        p.setSalePrice(r.salePrice());
        p.setCurrentPrice(r.salePrice() != null ? r.salePrice() : r.price());
        p.setStockQuantity(r.stockQuantity() == null ? 0 : r.stockQuantity());
        p.setCategory(category);
        p.setBrand(brand);
        p.setActive(r.active() == null || r.active());
        p.setFeatured(r.featured() != null && r.featured());
        p.setWarranty(r.warranty());
        p.setSeoTitle(r.seoTitle());
        p.setSeoDescription(r.seoDescription());

        boolean hasSlug = r.slug() != null && !r.slug().isBlank();
        if (isNew || (hasSlug && !SlugUtil.slugify(r.slug()).equals(p.getSlug()))) {
            p.setSlug(SlugUtil.unique(hasSlug ? r.slug() : r.name(),
                    s -> selfId == null ? repo.existsBySlug(s) : repo.existsBySlugAndIdNot(s, selfId)));
        }

        p.getImages().clear();
        if (r.images() != null) {
            int order = 0;
            for (ImageDto img : r.images()) {
                ProductImage pi = new ProductImage();
                pi.setProduct(p);
                pi.setUrl(img.url());
                pi.setAltText(img.altText());
                pi.setSortOrder(order++);
                p.getImages().add(pi);
            }
        }

        p.getSpecifications().clear();
        if (r.specifications() != null) {
            for (Map.Entry<String, String> e : r.specifications().entrySet()) {
                if (e.getKey() != null && !e.getKey().isBlank() && e.getValue() != null) {
                    p.getSpecifications().put(e.getKey().trim(), e.getValue());
                }
            }
        }
    }
}
