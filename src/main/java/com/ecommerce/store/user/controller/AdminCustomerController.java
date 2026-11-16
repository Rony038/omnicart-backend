package com.ecommerce.store.user.controller;

import com.ecommerce.store.common.dto.PageResponse;
import com.ecommerce.store.common.exception.ResourceNotFoundException;
import com.ecommerce.store.user.dto.UserDtos;
import com.ecommerce.store.user.enums.Role;
import com.ecommerce.store.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/customers")
@RequiredArgsConstructor
public class AdminCustomerController {
    private final UserRepository userRepository;

    // ----- customers -----
    @GetMapping
    @Transactional(readOnly = true)
    public PageResponse<UserDtos.UserDto> customers(@RequestParam(defaultValue = "") String q,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.from(userRepository.search(Role.CUSTOMER, q.trim(), pageable).map(UserDtos.UserDto::from));
    }

    @PatchMapping("/{id}/enabled")
    @Transactional
    public UserDtos.UserDto setCustomerEnabled(@PathVariable Long id, @RequestParam boolean value) {
        var u = userRepository.findById(id).filter(x -> x.getRole() == Role.CUSTOMER)
                .orElseThrow(() -> ResourceNotFoundException.of("Customer", id));
        u.setEnabled(value);
        return UserDtos.UserDto.from(userRepository.save(u));
    }
}
