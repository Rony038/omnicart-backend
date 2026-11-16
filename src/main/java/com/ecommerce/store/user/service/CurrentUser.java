package com.ecommerce.store.user.service;

import com.ecommerce.store.common.exception.BadRequestException;
import java.util.Optional;

import com.ecommerce.store.user.entity.User;
import com.ecommerce.store.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Resolves the logged-in user (if any) from the security context. */
@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final UserRepository users;

    public Optional<User> find() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return users.findByEmailIgnoreCase(auth.getName());
    }

    public User require() {
        return find().orElseThrow(() -> new BadRequestException("You must be logged in"));
    }
}
