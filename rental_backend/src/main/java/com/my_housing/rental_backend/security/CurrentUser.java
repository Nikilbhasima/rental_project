package com.my_housing.rental_backend.security;

import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.core.userInfo.repo.UserRepository;
import com.my_housing.rental_backend.enums.RoleName;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * The logged-in user, resolved from the access token.
 * The token's {@code sub} (principal name) is the user's public_id UUID — never trust a user id sent by the browser.
 */
@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final UserRepository userRepository;

    public User require() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            throw new NotFoundException("Not logged in.");
        }
        UUID publicId;
        try {
            publicId = UUID.fromString(auth.getName());
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("Not logged in.");
        }
        return userRepository.findByPublicId(publicId)
                .orElseThrow(() -> new NotFoundException("Account not found."));
    }

    public boolean hasRole(User user, RoleName role) {
        return user.getRoles().stream().anyMatch(r -> r.getName() == role);
    }

    public boolean isSuperAdmin(User user) {
        return hasRole(user, RoleName.SUPER_ADMIN);
    }
}
