package com.example.hotelbookingsystem.booking;

import com.example.hotelbookingsystem.guest.GuestService;
import com.example.hotelbookingsystem.room.Room;
import com.example.hotelbookingsystem.room.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/bookings")
public class BookingController {

    private static final List<String> PAYMENT_STATUSES = List.of("PENDING", "PAID", "FAILED", "REFUNDED");

    private final BookingService bookingService;
    private final GuestService guestService;
    private final RoomService roomService;

    // List
    @GetMapping
    public String list(Model model) {
        populateModel(model, new Booking());
        return "booking";
    }

    // Add form
    @GetMapping("/add")
    public String addForm(Model model) {
        Booking booking = new Booking();
        booking.setPaymentStatus("PENDING");
        populateModel(model, booking);
        return "booking";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute Booking booking, BindingResult bindingResult, Model model) {
        log.info("Booking submitted: {}", booking);

        if (validateDates(booking, bindingResult) || bindingResult.hasErrors()) {
            populateModel(model, booking);
            return "booking";
        }

        bookingService.save(booking);
        return "redirect:/bookings";
    }

    // Edit form
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Integer id, Model model) {
        populateModel(model, bookingService.getById(id));
        return "booking";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute Booking booking, BindingResult bindingResult, Model model) {
        log.info("Booking updated: {}", booking);

        if (validateDates(booking, bindingResult) || bindingResult.hasErrors()) {
            populateModel(model, booking);
            return "booking";
        }

        bookingService.save(booking);
        return "redirect:/bookings";
    }

    // Delete
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        bookingService.deleteById(id);
        return "redirect:/bookings";
    }

    private boolean validateDates(Booking booking, BindingResult bindingResult) {
        if (booking.getCheckIn() != null && booking.getCheckOut() != null && !booking.getCheckOut().isAfter(booking.getCheckIn())) {
            bindingResult.rejectValue("checkOut", "error.checkOut", "Check-out must be after check-in");
            return true;
        }
        return false;
    }

    private void populateModel(Model model, Booking booking) {
        List<Room> availableRooms = new ArrayList<>(roomService.getAvailable());
        if (booking.getRoom() != null && availableRooms.stream().noneMatch(r -> r.getId().equals(booking.getRoom().getId()))) {
            availableRooms.add(booking.getRoom());
        }

        model.addAttribute("booking", booking);
        model.addAttribute("bookings", bookingService.getAll());
        model.addAttribute("guests", guestService.getAll());
        model.addAttribute("availableRooms", availableRooms);
        model.addAttribute("paymentStatuses", PAYMENT_STATUSES);
    }
}
