package com.ecommerce.store.setting.service;

import com.ecommerce.store.common.exception.BadRequestException;
import com.ecommerce.store.common.exception.ResourceNotFoundException;
import com.ecommerce.store.page.dto.PageDto;
import com.ecommerce.store.page.repository.StaticPageRepository;
import com.ecommerce.store.setting.constant.SettingKeys;
import com.ecommerce.store.setting.repository.SiteSettingRepository;
import com.ecommerce.store.order.enums.DeliveryZone;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import com.ecommerce.store.setting.entity.SiteSetting;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SettingService {

    private final SiteSettingRepository repo;

    @Transactional(readOnly = true)
    public Map<String, String> getAll() {
        Map<String, String> all = new LinkedHashMap<>(SettingKeys.DEFAULTS);
        repo.findAll().forEach(s -> {
            if (all.containsKey(s.getKey())) all.put(s.getKey(), s.getValue() == null ? "" : s.getValue());
        });
        return all;
    }

    @Transactional
    public Map<String, String> update(Map<String, String> updates) {
        for (var e : updates.entrySet()) {
            if (!SettingKeys.DEFAULTS.containsKey(e.getKey())) {
                throw new BadRequestException("Unknown setting: " + e.getKey());
            }
            String value = e.getValue() == null ? "" : e.getValue().trim();
            if (e.getKey().startsWith("delivery.")) {
                try {
                    if (new BigDecimal(value).signum() < 0) throw new NumberFormatException();
                } catch (NumberFormatException ex) {
                    throw new BadRequestException(e.getKey() + " must be a non-negative number");
                }
            }
            SiteSetting s = repo.findById(e.getKey()).orElseGet(() -> new SiteSetting(e.getKey(), ""));
            s.setValue(value);
            repo.save(s);
        }
        return getAll();
    }

    /** Delivery charge for a zone; free when the free-delivery threshold is set (> 0) and reached. */
    @Transactional(readOnly = true)
    public BigDecimal deliveryCharge(DeliveryZone zone, BigDecimal subtotal) {
        Map<String, String> all = getAll();
        BigDecimal threshold = parse(all.get(SettingKeys.DELIVERY_FREE_THRESHOLD));
        if (threshold.signum() > 0 && subtotal.compareTo(threshold) >= 0) return BigDecimal.ZERO;
        return parse(all.get(zone == DeliveryZone.INSIDE_DHAKA
                ? SettingKeys.DELIVERY_INSIDE_DHAKA : SettingKeys.DELIVERY_OUTSIDE_DHAKA));
    }

    private BigDecimal parse(String v) {
        try {
            return v == null || v.isBlank() ? BigDecimal.ZERO : new BigDecimal(v.trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}
