package com.opencode.calculator.config;

import com.opencode.calculator.entity.RoleEntity;
import com.opencode.calculator.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public DataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) {
        if (java.util.Optional.ofNullable(roleRepository.findByCode("USER")).orElse(java.util.Optional.empty()).isEmpty()) {
            roleRepository.save(new RoleEntity(null, "User", "USER", null, null, null, null));
        }
        if (java.util.Optional.ofNullable(roleRepository.findByCode("ADMIN")).orElse(java.util.Optional.empty()).isEmpty()) {
            roleRepository.save(new RoleEntity(null, "Admin", "ADMIN", null, null, null, null));
        }
    }
}
