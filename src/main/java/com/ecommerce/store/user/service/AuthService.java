package com.ecommerce.store.user.service;

import com.ecommerce.store.common.exception.BadRequestException;
import com.ecommerce.store.security.JwtService;
import com.ecommerce.store.user.enums.Role;
import com.ecommerce.store.user.entity.User;
import com.ecommerce.store.user.dto.UserDtos.*;
import com.ecommerce.store.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwt;
    private final CurrentUser currentUser;

    @Transactional
    public AuthResponse register(RegisterRequest r) {
        if (users.existsByEmailIgnoreCase(r.email())) {
            throw new BadRequestException("An account with this email already exists");
        }
        User u = new User();
        u.setFullName(r.fullName().trim());
        u.setEmail(r.email().trim().toLowerCase());
        u.setPhone(r.phone().trim());
        u.setPasswordHash(encoder.encode(r.password()));
        u.setRole(Role.CUSTOMER);
        users.save(u);
        return new AuthResponse(jwt.generateToken(u), UserDto.from(u));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest r) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(r.email().trim(), r.password()));
        User u = users.findByEmailIgnoreCase(r.email().trim()).orElseThrow();
        return new AuthResponse(jwt.generateToken(u), UserDto.from(u));
    }

    @Transactional(readOnly = true)
    public UserDto profile() {
        return UserDto.from(currentUser.require());
    }

    @Transactional
    public UserDto updateProfile(UpdateProfileRequest r) {
        User u = currentUser.require();
        u.setFullName(r.fullName().trim());
        u.setPhone(r.phone().trim());
        u.setAddress(r.address());
        u.setDistrict(r.district());
        return UserDto.from(users.save(u));
    }

    @Transactional
    public void changePassword(ChangePasswordRequest r) {
        User u = currentUser.require();
        if (!encoder.matches(r.currentPassword(), u.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        u.setPasswordHash(encoder.encode(r.newPassword()));
        users.save(u);
    }
}
