package com.utsavpath.config;

import com.utsavpath.entity.Admin;
import com.utsavpath.repository.AdminRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        Admin admin = adminRepository.findByEmail("admin@gmail.com").orElse(null);
        if (admin == null) {
            admin = new Admin();
        }
        admin.setName("Utsav Yadav");
        admin.setEmail("admin@gmail.com");
        admin.setPasswordHash(passwordEncoder.encode("Test@12345678"));
        admin.setRole("ROLE_SUPER_ADMIN");
        adminRepository.save(admin);
        System.out.println("Admin updated/created: admin@gmail.com / Test@12345678");
    }
}
