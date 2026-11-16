package com.ecommerce.store.banner.service;

import com.ecommerce.store.banner.dto.BannerDto;
import com.ecommerce.store.banner.dto.BannerRequest;
import com.ecommerce.store.banner.entity.Banner;
import com.ecommerce.store.banner.enums.BannerPosition;
import com.ecommerce.store.banner.repository.BannerRepository;
import com.ecommerce.store.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BannerService {
    private final BannerRepository banners;

    // ---------- banners ----------
    @Transactional(readOnly = true)
    public List<BannerDto> publicBanners(BannerPosition position) {
        return banners.findByActiveTrueAndPositionOrderBySortOrderAscIdAsc(position)
                .stream().map(BannerDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BannerDto> adminBanners() {
        return banners.findAllByOrderByPositionAscSortOrderAscIdAsc().stream().map(BannerDto::from).toList();
    }

    @Transactional
    public BannerDto createBanner(BannerRequest r) {
        Banner b = new Banner();
        applyBanner(b, r);
        return BannerDto.from(banners.save(b));
    }

    @Transactional
    public BannerDto updateBanner(Long id, BannerRequest r) {
        Banner b = banners.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Banner", id));
        applyBanner(b, r);
        return BannerDto.from(banners.save(b));
    }

    @Transactional
    public void deleteBanner(Long id) {
        if (!banners.existsById(id)) throw ResourceNotFoundException.of("Banner", id);
        banners.deleteById(id);
    }

    private void applyBanner(Banner b, BannerRequest r) {
        b.setTitle(r.title());
        b.setSubtitle(r.subtitle());
        b.setImageUrl(r.imageUrl());
        b.setMobileImageUrl(r.mobileImageUrl());
        b.setLinkUrl(r.linkUrl());
        b.setPosition(r.position());
        b.setSortOrder(r.sortOrder() == null ? 0 : r.sortOrder());
        b.setActive(r.active() == null || r.active());
    }
}
