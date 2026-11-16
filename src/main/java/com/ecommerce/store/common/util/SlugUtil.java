package com.ecommerce.store.common.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.function.Predicate;

public final class SlugUtil {

    private SlugUtil() {}

    public static String slugify(String input) {
        if (input == null) return "";
        String n = Normalizer.normalize(input, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return n.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-+|-+$)", "");
    }

    /** Slugifies {@code base} and appends -2, -3 ... until {@code exists} returns false. */
    public static String unique(String base, Predicate<String> exists) {
        String slug = slugify(base);
        if (slug.isEmpty()) slug = "item";
        String candidate = slug;
        int i = 2;
        while (exists.test(candidate)) {
            candidate = slug + "-" + i++;
        }
        return candidate;
    }
}
