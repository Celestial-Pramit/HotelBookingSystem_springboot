package com.example.hotelbookingsystem.dashboard;

import com.example.hotelbookingsystem.booking.Booking;
import com.example.hotelbookingsystem.booking.BookingRepository;
import com.example.hotelbookingsystem.guest.GuestRepository;
import com.example.hotelbookingsystem.room.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final GuestRepository guestRepository;
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        long totalGuests = guestRepository.count();
        long totalBookings = bookingRepository.count();
        long availableRooms = roomRepository.countByStatus("AVAILABLE");
        long occupiedRooms = roomRepository.countByStatus("OCCUPIED");
        long totalRooms = availableRooms + occupiedRooms;
        double occupancyRate = totalRooms > 0 ? Math.round((occupiedRooms * 1000.0) / totalRooms) / 10.0 : 0;
        List<Booking> recentBookings = bookingRepository.findTop5ByOrderByCheckInDesc();

        DashboardStats stats = new DashboardStats(
                totalGuests, totalBookings, availableRooms, occupiedRooms, occupancyRate, recentBookings);

        log.info("Dashboard loaded: {} guests, {} bookings, occupancy {}%", totalGuests, totalBookings, occupancyRate);

        model.addAttribute("stats", stats);
        return "index";
    }
}
