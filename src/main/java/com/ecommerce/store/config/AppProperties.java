package com.ecommerce.store.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Cors cors, Storage storage, Admin admin, Store store) {
    public record Jwt(String secret, long expirationMinutes) {}
    public record Cors(List<String> allowedOrigins) {}
    public record Storage(String type, String uploadDir, String publicBasePath) {}
    public record Admin(String name, String email, String password) {}
    public record Store(int newProductDays) {}
}
