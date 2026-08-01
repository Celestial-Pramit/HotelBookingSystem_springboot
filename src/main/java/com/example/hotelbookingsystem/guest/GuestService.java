package com.example.hotelbookingsystem.guest;

import com.example.hotelbookingsystem.booking.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GuestService {

    private final GuestRepository guestRepository;
    private final BookingRepository bookingRepository;

    public List<Guest> getAll() {
        return guestRepository.findAll();
    }

    public List<Guest> search(String keyword) {
        if (StringUtils.hasText(keyword)) {
            String k = keyword.trim();
            log.info("Searching guests with keyword: {}", k);
            return guestRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPassportNumberContainingIgnoreCase(k, k, k);
        }
        return getAll();
    }

    public Guest getById(int id) {
        return guestRepository.findById(id).orElse(null);
    }

    public void save(Guest guest) {
        guestRepository.save(guest);
    }

    public boolean deleteById(int id) {
        if (bookingRepository.countByGuestId(id) > 0) {
            log.info("Guest {} has bookings, deletion blocked", id);
            return false;
        }
        guestRepository.deleteById(id);
        log.info("Guest {} has been deleted", id);
        return true;
    }
}
