package com.outfitanalyzer.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DefaultUserService {
    private static final String DEFAULT_EMAIL = "local@fitcheck.dev";

    private final AppUserRepository userRepository;

    public DefaultUserService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public AppUser getOrCreateDefaultUser() {
        return userRepository.findByEmail(DEFAULT_EMAIL)
                .orElseGet(() -> userRepository.save(new AppUser(DEFAULT_EMAIL)));
    }
}
