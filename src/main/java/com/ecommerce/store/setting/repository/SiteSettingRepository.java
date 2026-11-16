package com.ecommerce.store.setting.repository;

import com.ecommerce.store.setting.entity.SiteSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiteSettingRepository extends JpaRepository<SiteSetting, String> {}