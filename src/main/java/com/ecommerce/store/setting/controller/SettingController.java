package com.ecommerce.store.setting.controller;

import com.ecommerce.store.page.dto.PageDto;
import com.ecommerce.store.page.service.StaticPageService;
import com.ecommerce.store.setting.service.SettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class SettingController {
    private final SettingService settingService;

    /** Logo, contact info, social links, delivery charges ... (blank until filled in the admin dashboard). */
    @GetMapping("/settings")
    public Map<String, String> settings() {
        return settingService.getAll();
    }
}
