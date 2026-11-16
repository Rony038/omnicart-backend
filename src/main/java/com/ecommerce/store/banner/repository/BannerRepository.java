package com.ecommerce.store.banner.repository;

import com.ecommerce.store.banner.entity.Banner;
import com.ecommerce.store.banner.enums.BannerPosition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BannerRepository extends JpaRepository<Banner, Long> {
    List<Banner> findByActiveTrueAndPositionOrderBySortOrderAscIdAsc(BannerPosition position);
    List<Banner> findAllByOrderByPositionAscSortOrderAscIdAsc();
}