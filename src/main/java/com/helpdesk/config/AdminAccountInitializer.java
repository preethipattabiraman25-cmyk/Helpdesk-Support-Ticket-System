
package com.helpdesk.config;

import com.helpdesk.model.User;
import com.helpdesk.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminAccountInitializer {

    @Bean
    public CommandLineRunner createAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (userRepository.findByRole("ADMIN").isEmpty()) {

                String email = System.getenv("ADMIN_EMAIL");
                String password = System.getenv("ADMIN_PASSWORD");

                if (email == null || email.isBlank()
                        || password == null || password.isBlank()) {
                    System.out.println(
                        "Admin not created. Set ADMIN_EMAIL and ADMIN_PASSWORD."
                    );
                    return;
                }

                User admin = new User();
                admin.setName("System Admin");
                admin.setEmail(email);
                admin.setPassword(passwordEncoder.encode(password));
                admin.setRole("ADMIN");
                admin.setDepartment("Administration");

                userRepository.save(admin);

                System.out.println("First ADMIN account created successfully!");
            }
        };
    }
}
