package com.kate.neways.account;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository userRepository;

    AppUserDetailsService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        AppUser user = userRepository.findByEmail(email.toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new UsernameNotFoundException("No user with this email"));

        String[] roles = user.getRoles().stream().map(Role::getCode).toArray(String[]::new);

        return User.withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles(roles)
                .build();
    }
}
