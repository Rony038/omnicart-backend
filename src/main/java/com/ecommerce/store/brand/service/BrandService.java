package com.ecommerce.store.brand.service;

import com.ecommerce.store.brand.dto.BrandDto;
import com.ecommerce.store.brand.dto.BrandRequest;
import com.ecommerce.store.brand.entity.Brand;
import com.ecommerce.store.brand.repository.BrandRepository;
import com.ecommerce.store.common.exception.BadRequestException;
import com.ecommerce.store.common.exception.ResourceNotFoundException;
import com.ecommerce.store.common.util.SlugUtil;
import java.util.List;

import com.ecommerce.store.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BrandService {

    private final BrandRepository repo;
    private final ProductRepository products;

    @Transactional(readOnly = true)
    public List<BrandDto> publicList() {
        return repo.findByActiveTrueOrderByNameAsc().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<BrandDto> adminList() {
        return repo.findAllByOrderByNameAsc().stream().map(this::toDto).toList();
    }

    @Transactional
    public BrandDto create(BrandRequest r) {
        Brand b = new Brand();
        apply(b, r);
        return toDto(repo.save(b));
    }

    @Transactional
    public BrandDto update(Long id, BrandRequest r) {
        Brand b = repo.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Brand", id));
        apply(b, r);
        return toDto(repo.save(b));
    }

    @Transactional
    public void delete(Long id) {
        Brand b = repo.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Brand", id));
        if (products.existsByBrandId(id)) throw new BadRequestException("This brand still has products");
        repo.delete(b);
    }

    private void apply(Brand b, BrandRequest r) {
        boolean isNew = b.getId() == null;
        b.setName(r.name().trim());
        b.setLogoUrl(r.logoUrl() == null || r.logoUrl().isBlank() ? null : r.logoUrl());
        b.setActive(r.active() == null || r.active());
        Long selfId = b.getId();
        boolean hasSlug = r.slug() != null && !r.slug().isBlank();
        if (isNew || (hasSlug && !SlugUtil.slugify(r.slug()).equals(b.getSlug()))) {
            b.setSlug(SlugUtil.unique(hasSlug ? r.slug() : r.name(),
                    s -> selfId == null ? repo.existsBySlug(s) : repo.existsBySlugAndIdNot(s, selfId)));
        }
    }

    private BrandDto toDto(Brand b) {
        return new BrandDto(b.getId(), b.getName(), b.getSlug(), b.getLogoUrl(), b.isActive());
    }
}
