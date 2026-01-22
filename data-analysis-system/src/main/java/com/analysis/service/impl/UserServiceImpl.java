package com.analysis.service.impl;

import com.analysis.dao.UserRepository;
import com.analysis.entity.User;
import com.analysis.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public boolean authenticate(String username, String password) {
        return userRepository.findByUsername(username)
                .map(user -> user.getPassword().equals(password))
                .orElse(false);
    }

    @Override
    public void initDefaultUser() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User("admin", "admin123");
            admin.setEmail("admin@analysis.com");
            admin.setRole("ADMIN");
            userRepository.save(admin);
        }
    }
}
