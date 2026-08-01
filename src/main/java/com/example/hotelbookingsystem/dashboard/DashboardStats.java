package com.example.hotelbookingsystem.dashboard;

import com.example.hotelbookingsystem.booking.Booking;

import java.util.List;

public record DashboardStats(
        long totalGuests,
        long totalBookings,
        long availableRooms,
        long occupiedRooms,
        double occupancyRate,
        List<Booking> recentBookings) {
}
