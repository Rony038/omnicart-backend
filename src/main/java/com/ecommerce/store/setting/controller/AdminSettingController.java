package com.ecommerce.store.setting.controller;

import com.ecommerce.store.setting.service.SettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Admin endpoints for site settings. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminSettingController {
    private final SettingService settings;

    // ----- site settings (logo, contact info, social links, delivery charges) -----
    @GetMapping("/settings")
    public Map<String, String> settings() {
        return settings.getAll();
    }

    @PutMapping("/settings")
    public Map<String, String> updateSettings(@RequestBody Map<String, String> updates) {
        return settings.update(updates);
    }
}
