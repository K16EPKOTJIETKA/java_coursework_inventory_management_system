package com.example.coursework_danilov_v.seeding;

import com.example.coursework_danilov_v.model.Role;
import com.example.coursework_danilov_v.repository.RoleRepository;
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
            Role admin = new Role();
            admin.setName("admin");
            roleRepository.save(admin);

            Role user = new Role();
            user.setName("manager");
            roleRepository.save(user);

            System.out.println("Roles ADMIN and MANAGER have been initialized in PostgreSQL.");
        }
    }
}
