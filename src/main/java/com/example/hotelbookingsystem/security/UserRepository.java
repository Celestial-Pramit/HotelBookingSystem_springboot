package com.example.hotelbookingsystem.security;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {

    // SELECT * FROM users WHERE email = ?
    User findByEmail(String email);
}
