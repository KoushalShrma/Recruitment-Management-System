package com.RMSTask.repositories;

import com.RMSTask.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {
    // Email se user nikalne ke liye (login ke time)
    Optional<User> findByEmail(String email);
}
