
package com.helpdesk.service;

import com.helpdesk.model.User;
import com.helpdesk.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(
            String name,
            String email,
            String password,
            String department) {

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered");
        }

        User user = new User();

        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("CUSTOMER");
        user.setDepartment(department);

        return userRepository.save(user);
    }
    public User registerAgent(
        String name,
        String email,
        String password,
        String department) {

    if (userRepository.existsByEmail(email)) {
        throw new IllegalArgumentException(
                "Email is already registered");
    }

    User agent = new User();

    agent.setName(name);
    agent.setEmail(email);
    agent.setPassword(passwordEncoder.encode(password));
    agent.setRole("AGENT");
    agent.setDepartment(department);

    return userRepository.save(agent);
}
}
