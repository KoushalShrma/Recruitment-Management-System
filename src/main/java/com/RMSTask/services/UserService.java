package com.RMSTask.services;

import com.RMSTask.models.User;
import com.RMSTask.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService{

    @Autowired
    private UserRepository ur;

    @Autowired
    private PasswordEncoder passwordEncoder; // BCrypt from SecurityConfig

    // Signup: password ko BCrypt se hash karke save karte hain
    public User signup(User user) {
        if (user.getPasswordHash() != null) {
            String encoded = passwordEncoder.encode(user.getPasswordHash());
            user.setPasswordHash(encoded);
        }
        return ur.save(user);
    }

    // Login verify: BCrypt matches
    public Optional<User> validateLogin(String email, String rawPassword) {
        return ur.findByEmail(email)
                .filter(u -> u.getPasswordHash() != null && passwordEncoder.matches(rawPassword, u.getPasswordHash()));
    }

    public Optional<User> findByEmail(String email) {
        return ur.findByEmail(email);
    }

    public Optional<User> findById(Long id) { return ur.findById(id); }

    public List<User> findAll() { return ur.findAll(); }
}
