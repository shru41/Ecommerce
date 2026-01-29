package com.ecommerce.user.config;

import com.ecommerce.user.entity.Role;
import com.ecommerce.user.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {
        if (roleRepository.count() == 0) {
            roleRepository.save(new Role(null, Role.RoleType.USER));
            roleRepository.save(new Role(null, Role.RoleType.ADMIN));
            roleRepository.save(new Role(null, Role.RoleType.SUPER_ADMIN));
        }
    }
}
