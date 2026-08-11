package com.example.hotelbookingsystem.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public void signup(User user) {
        userRepository.save(user);
        log.info("User signed up: {}", user.getEmail());
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}
