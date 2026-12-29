package com.company.usercreation;

import com.company.usercreation.model.Admin;
import com.company.usercreation.repository.AdminRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class UsercreationApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(UsercreationApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(UsercreationApplication.class, args);
    }

    @Bean
    public CommandLineRunner run(PasswordEncoder passwordEncoder, AdminRepository adminRepository) {
        return args -> {
            if (adminRepository.findByUsername("admin") == null) {
                Admin admin = new Admin();
                admin.setUsername("admin");
                admin.setPasswordHash(passwordEncoder.encode("admin"));
                adminRepository.save(admin);
                System.out.println("ADMIN USER CREATED AUTOMATICALLY");
            }
        };
    }
}