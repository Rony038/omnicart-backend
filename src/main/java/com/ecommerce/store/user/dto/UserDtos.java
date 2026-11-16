package com.ecommerce.store.user.dto;

import com.ecommerce.store.user.enums.Role;
import com.ecommerce.store.user.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class UserDtos {

    private UserDtos() {}

    public static final String BD_PHONE = "^(\\+?88)?01[3-9]\\d{8}$";

    public record UserDto(Long id, String fullName, String email, String phone, String address,
                          String district, Role role, boolean enabled, Instant createdAt) {
        public static UserDto from(User u) {
            return new UserDto(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getAddress(),
                    u.getDistrict(), u.getRole(), u.isEnabled(), u.getCreatedAt());
        }
    }

    public record RegisterRequest(
            @NotBlank @Size(max = 150) String fullName,
            @NotBlank @Email @Size(max = 200) String email,
            @NotBlank @Pattern(regexp = BD_PHONE, message = "Enter a valid Bangladeshi mobile number") String phone,
            @NotBlank @Size(min = 6, max = 100) String password) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    public record AuthResponse(String token, UserDto user) {}

    public record UpdateProfileRequest(
            @NotBlank @Size(max = 150) String fullName,
            @NotBlank @Pattern(regexp = BD_PHONE, message = "Enter a valid Bangladeshi mobile number") String phone,
            @Size(max = 500) String address,
            @Size(max = 100) String district) {}

    public record ChangePasswordRequest(@NotBlank String currentPassword,
                                        @NotBlank @Size(min = 6, max = 100) String newPassword) {}
}
