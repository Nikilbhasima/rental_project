package com.my_housing.rental_backend.security;

import com.my_housing.rental_backend.core.userInfo.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountSecurityService {

    private final UserRepository userRepository;
    private final LockoutProperties lockout;
    private final Clock clock;

    @Transactional
    public void recordFailedLogin(String login) {
        userRepository.findByLogin(login).ifPresent(user -> {
            Instant now = clock.instant();
            userRepository.registerFailedLogin(
                    user.getId(), lockout.maxAttempts(), now.plus(lockout.duration()), now);
        });
    }

    @Transactional
    public void recordSuccessfulLogin(String principalName) {
        UUID publicId;
        try {
            publicId = UUID.fromString(principalName);
        } catch (IllegalArgumentException e) {
            return; // not one of our user principals
        }
        userRepository.findByPublicId(publicId)
                .ifPresent(user -> userRepository.clearLoginFailures(user.getId()));
    }
}
