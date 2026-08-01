package com.example.hotelbookingsystem.guest;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GuestRepository extends JpaRepository<Guest, Integer> {

    // SELECT * FROM guest WHERE name LIKE ? OR email LIKE ? OR passport_number LIKE ?
    List<Guest> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPassportNumberContainingIgnoreCase(String name, String email, String passportNumber);
}
