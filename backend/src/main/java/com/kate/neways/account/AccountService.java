package com.kate.neways.account;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
class AccountService {

    private static final String DEFAULT_ROLE = "USER";

    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    AccountService(AppUserRepository userRepository,
                   RoleRepository roleRepository,
                   PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    AccountResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }

        AppUser user = new AppUser(email, passwordEncoder.encode(request.password()));
        user.addRole(roleRepository.getReferenceById(DEFAULT_ROLE));
        userRepository.saveAndFlush(user);

        return new AccountResponse(user.getId(), user.getEmail());
    }
}
