package com.example.hotelbookingsystem.booking;

import com.example.hotelbookingsystem.guest.Guest;
import com.example.hotelbookingsystem.guest.GuestRepository;
import com.example.hotelbookingsystem.room.Room;
import com.example.hotelbookingsystem.room.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final GuestRepository guestRepository;
    private final RoomRepository roomRepository;

    public List<Booking> getAll() {
        return bookingRepository.findAllByOrderByCheckInDesc();
    }

    public Booking getById(int id) {
        return bookingRepository.findById(id).orElse(null);
    }

    public void save(Booking booking) {
        Guest guest = guestRepository.findById(booking.getGuest().getId()).orElse(null);
        Room room = roomRepository.findById(booking.getRoom().getId()).orElse(null);
        booking.setGuest(guest);
        booking.setRoom(room);
        booking.setDays(computeDays(booking));
        booking.setAmount(computeAmount(booking));
        bookingRepository.save(booking);
        room.setStatus("OCCUPIED");
        roomRepository.save(room);
        log.info("Booking for guest {} in room {} has been saved ({} nights, amount {})",
                booking.getGuest().getName(), booking.getRoom().getRoomNumber(), booking.getDays(), booking.getAmount());
    }

    public void deleteById(int id) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking != null && booking.getRoom() != null) {
            booking.getRoom().setStatus("AVAILABLE");
            roomRepository.save(booking.getRoom());
        }
        bookingRepository.deleteById(id);
        log.info("Booking {} has been deleted", id);
    }

    private int computeDays(Booking booking) {
        return (int) ChronoUnit.DAYS.between(booking.getCheckIn(), booking.getCheckOut());
    }

    private double computeAmount(Booking booking) {
        double amount = booking.getDays() * booking.getRoom().getPrice();
        return Math.round(amount * 100.0) / 100.0;
    }
}
