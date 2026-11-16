package com.ecommerce.store.config;

import com.ecommerce.store.category.entity.Category;
import com.ecommerce.store.category.repository.CategoryRepository;
import com.ecommerce.store.common.util.SlugUtil;
import com.ecommerce.store.setting.constant.SettingKeys;
import com.ecommerce.store.setting.entity.SiteSetting;
import com.ecommerce.store.page.entity.StaticPage;
import com.ecommerce.store.setting.repository.SiteSettingRepository;
import com.ecommerce.store.page.repository.StaticPageRepository;
import com.ecommerce.store.user.enums.Role;
import com.ecommerce.store.user.entity.User;
import com.ecommerce.store.user.repository.UserRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Seeds the first admin, empty site settings, default pages and an initial category tree (only when missing). */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppProperties props;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final SiteSettingRepository settings;
    private final StaticPageRepository pages;
    private final CategoryRepository categories;

    @Override
    @Transactional
    public void run(String... args) {
        seedAdmin();
        seedSettings();
        seedPages();
        seedCategories();
    }

    private void seedAdmin() {
        if (users.existsByRole(Role.ADMIN)) return;
        var a = props.admin();
        User u = new User();
        u.setFullName(a.name());
        u.setEmail(a.email().toLowerCase());
        u.setPasswordHash(encoder.encode(a.password()));
        u.setRole(Role.ADMIN);
        users.save(u);
        log.warn("Created default admin account '{}'. Change its password immediately!", a.email());
    }

    private void seedSettings() {
        SettingKeys.DEFAULTS.forEach((k, v) -> {
            if (!settings.existsById(k)) settings.save(new SiteSetting(k, v));
        });
    }

    private void seedPages() {
        Map<String, String> defaults = new LinkedHashMap<>();
        defaults.put("privacy-policy", "Privacy Policy");
        defaults.put("return-refund", "Return & Refund");
        defaults.forEach((slug, title) -> {
            if (!pages.existsBySlug(slug)) {
                StaticPage p = new StaticPage();
                p.setSlug(slug);
                p.setTitle(title);
                p.setContent("");
                pages.save(p);
            }
        });
    }

    /** Category tree mirroring the reference store. Edit freely from the admin dashboard. "Name|slug" sets a slug. */
    private void seedCategories() {
        if (categories.count() > 0) return;
        Map<String, List<String>> tree = new LinkedHashMap<>();
        tree.put("Car Accessories", List.of("Jump Starter"));
        tree.put("Gadget", List.of("Daily Lifestyle", "Electric", "Gimbal", "Neckband", "Portable Printer", "Power Bank"));
        tree.put("Home Safety", List.of("Gas Detector"));
        tree.put("Networking", List.of("Router", "Pocket Router", "WiFi Adapter", "Connector"));
        tree.put("Security", List.of("CC Camera", "IP Camera", "Portable WiFi Camera", "Door Lock", "Other|other-security"));
        tree.put("Accessories", List.of("Bluetooth Headphone", "Bluetooth Speakers", "Docks & Stands", "Earbuds",
                "Earphone", "Headphone", "Headphone Stand", "Keyboard", "Microphone", "Webcam"));
        tree.put("Electronics", List.of("Rechargeable Fan", "Light", "Solar Light", "Battery Charger"));

        int order = 0;
        for (var e : tree.entrySet()) {
            Category parent = new Category();
            parent.setName(e.getKey());
            parent.setSlug(SlugUtil.slugify(e.getKey()));
            parent.setSortOrder(order++);
            categories.save(parent);
            int childOrder = 0;
            for (String entry : e.getValue()) {
                String[] parts = entry.split("\\|");
                Category child = new Category();
                child.setName(parts[0]);
                child.setSlug(parts.length > 1 ? parts[1] : SlugUtil.slugify(parts[0]));
                child.setParent(parent);
                child.setSortOrder(childOrder++);
                categories.save(child);
            }
        }
        log.info("Seeded {} categories", categories.count());
    }
}
