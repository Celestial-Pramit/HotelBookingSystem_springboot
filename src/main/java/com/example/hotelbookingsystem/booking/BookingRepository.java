package com.example.hotelbookingsystem.booking;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Integer> {

    // SELECT * FROM booking ORDER BY check_in DESC
    List<Booking> findAllByOrderByCheckInDesc();

    // SELECT TOP 5 * FROM booking ORDER BY check_in DESC
    List<Booking> findTop5ByOrderByCheckInDesc();

    // SELECT COUNT(*) FROM booking WHERE guest_id = ?
    long countByGuestId(Integer guestId);
}
