package com.ecommerce.store.setting.constant;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * All editable site settings with their defaults. Branding and contact details are intentionally blank
 * so the owner can fill them in from the admin dashboard.
 */
public final class SettingKeys {

    private SettingKeys() {}

    public static final String DELIVERY_INSIDE_DHAKA = "delivery.inside_dhaka";
    public static final String DELIVERY_OUTSIDE_DHAKA = "delivery.outside_dhaka";
    public static final String DELIVERY_FREE_THRESHOLD = "delivery.free_threshold";

    public static final Map<String, String> DEFAULTS;

    static {
        Map<String, String> m = new LinkedHashMap<>();
        // branding (blank)
        m.put("site.name", "");
        m.put("site.tagline", "");
        m.put("site.logo_url", "");
        m.put("site.favicon_url", "");
        // contact (blank)
        m.put("contact.phone_1", "");
        m.put("contact.phone_2", "");
        m.put("contact.email", "");
        m.put("contact.address", "");
        m.put("contact.whatsapp", "");
        m.put("contact.business_hours", "");
        // social (blank)
        m.put("social.facebook", "");
        m.put("social.instagram", "");
        m.put("social.youtube", "");
        // footer / SEO (blank)
        m.put("footer.about_text", "");
        m.put("footer.copyright", "");
        m.put("seo.default_title", "");
        m.put("seo.default_description", "");
        // delivery (configurable; "0" threshold = free delivery disabled)
        m.put(DELIVERY_INSIDE_DHAKA, "60");
        m.put(DELIVERY_OUTSIDE_DHAKA, "120");
        m.put(DELIVERY_FREE_THRESHOLD, "0");
        DEFAULTS = Collections.unmodifiableMap(m);
    }
}
