# HotelBookingSystem - All Source Code

Spring Boot + Thymeleaf hotel booking management system with MySQL.

---

## Java Files

### 1. HotelBookingSystemApplication.java

```java
package com.example.hotelbookingsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class    HotelBookingSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(HotelBookingSystemApplication.class, args);
    }

}
```

---

### 2. Room.java

```java
package com.example.hotelbookingsystem.room;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "room")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Room number is required")
    @Column(name = "room_number")
    private String roomNumber;

    @NotNull(message = "Floor is required")
    @Min(value = 1, message = "Floor must be at least 1")
    @Max(value = 20, message = "Floor must be at most 20")
    private Integer floor;

    @NotBlank(message = "Room type is required")
    private String type;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "1.0", message = "Price must be more than 0")
    @DecimalMax(value = "9999.99", message = "Price must be less than 10000")
    private Double price;

    private String status;
}
```

---

### 3. RoomRepository.java

```java
package com.example.hotelbookingsystem.room;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Integer> {

    // SELECT * FROM room ORDER BY room_number
    List<Room> findAllByOrderByRoomNumber();

    // SELECT COUNT(*) FROM room WHERE status = ?
    long countByStatus(String status);
}
```

---

### 4. RoomService.java

```java
package com.example.hotelbookingsystem.room;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;

    public List<Room> getAll() {
        return roomRepository.findAllByOrderByRoomNumber();
    }

    public List<Room> getAvailable() {
        return getAll().stream()
                .filter(room -> "AVAILABLE".equals(room.getStatus()))
                .toList();
    }

    public Room getById(int id) {
        return roomRepository.findById(id).orElse(null);
    }
}
```

---

### 5. Guest.java

```java
package com.example.hotelbookingsystem.guest;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "guest")
public class Guest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Full name is required")
    @Size(min = 3, max = 100, message = "Name must be 3-100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^\\+?[0-9\\s\\-]{7,20}$", message = "Enter a valid mobile number")
    private String mobile;

    @NotBlank(message = "Passport number is required")
    @Pattern(regexp = "^[A-Za-z0-9]{6,12}$", message = "Passport must be 6-12 alphanumeric characters")
    @Column(name = "passport_number")
    private String passportNumber;

    @NotNull(message = "Passport expiry date is required")
    @Future(message = "Passport expiry must be a future date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "passport_expiry")
    private LocalDate passportExpiry;

    @NotBlank(message = "Country is required")
    private String country;

    @Column(name = "special_request")
    private String specialRequest;
}
```

---

### 6. GuestRepository.java

```java
package com.example.hotelbookingsystem.guest;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GuestRepository extends JpaRepository<Guest, Integer> {

    // SELECT * FROM guest WHERE name LIKE ? OR email LIKE ? OR passport_number LIKE ?
    List<Guest> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPassportNumberContainingIgnoreCase(String name, String email, String passportNumber);
}
```

---

### 7. GuestService.java

```java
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
```

---

### 8. GuestController.java

```java
package com.example.hotelbookingsystem.guest;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/guests")
public class GuestController {

    private final GuestService guestService;

    // List + Search
    @GetMapping
    public String list(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("guests", guestService.search(keyword));
        model.addAttribute("guest", new Guest());
        return "guest";
    }

    // Add form
    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("guests", guestService.getAll());
        model.addAttribute("guest", new Guest());
        return "guest";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute Guest guest, BindingResult bindingResult, Model model) {
        log.info("Guest submitted: {}", guest);

        if (bindingResult.hasErrors()) {
            model.addAttribute("guests", guestService.getAll());
            return "guest";
        }

        guestService.save(guest);
        log.info("Guest {} has been saved", guest.getId());

        return "redirect:/guests";
    }

    // Edit form
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Integer id, Model model) {
        model.addAttribute("guests", guestService.getAll());
        model.addAttribute("guest", guestService.getById(id));
        return "guest";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute Guest guest, BindingResult bindingResult, Model model) {
        log.info("Guest updated: {}", guest);

        if (bindingResult.hasErrors()) {
            model.addAttribute("guests", guestService.getAll());
            return "guest";
        }

        guestService.save(guest);
        log.info("Guest {} has been updated", guest.getId());

        return "redirect:/guests";
    }

    // Delete
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        if (!guestService.deleteById(id)) {
            redirectAttributes.addFlashAttribute("error",
                    "Cannot delete this guest because they have existing bookings. Delete those bookings first.");
            return "redirect:/guests";
        }
        log.info("Guest {} has been deleted", id);
        return "redirect:/guests";
    }
}
```

---

### 9. Booking.java

```java
package com.example.hotelbookingsystem.booking;

import com.example.hotelbookingsystem.guest.Guest;
import com.example.hotelbookingsystem.room.Room;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "booking")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "guest_id")
    @NotNull(message = "Select a guest")
    private Guest guest;

    @ManyToOne
    @JoinColumn(name = "room_id")
    @NotNull(message = "Select a room")
    private Room room;

    @NotNull(message = "Check-in date is required")
    @FutureOrPresent(message = "Check-in cannot be in the past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "check_in")
    private LocalDate checkIn;

    @NotNull(message = "Check-out date is required")
    @Future(message = "Check-out must be a future date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "check_out")
    private LocalDate checkOut;

    private Integer days;

    private Double amount;

    @Column(name = "payment_status")
    private String paymentStatus;
}
```

---

### 10. BookingRepository.java

```java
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
```

---

### 11. BookingService.java

```java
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
```

---

### 12. BookingController.java

```java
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
```

---

### 13. DashboardStats.java

```java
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
```

---

### 14. DashboardController.java

```java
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
```

---

### 15. HotelBookingSystemApplicationTests.java

```java
package com.example.hotelbookingsystem;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class HotelBookingSystemApplicationTests {

    @Test
    void contextLoads() {
    }

}
```

---

## Configuration Files

### 16. application.properties (main)

```properties
spring.application.name=HotelBookingSystem
server.port=9090

spring.datasource.url=jdbc:mysql://localhost:3306/hotel_booking_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=12345!!
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.sql.init.mode=always
spring.jpa.defer-datasource-initialization=true
```

---

### 17. application.properties (test)

```properties
spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=create-drop
spring.sql.init.mode=never
```

---

### 18. data.sql

```sql
-- Predefined hotel rooms (hardcoded reference data)
-- Idempotent: INSERT IGNORE skips rows whose primary key already exists.
INSERT IGNORE INTO room (id, room_number, floor, type, price, status) VALUES
    (1,  '101', 1, 'STANDARD', 120.00, 'AVAILABLE'),
    (2,  '102', 1, 'DELUXE',   220.00, 'AVAILABLE'),
    (3,  '103', 1, 'SUITE',    420.00, 'AVAILABLE'),
    (4,  '201', 2, 'STANDARD', 120.00, 'AVAILABLE'),
    (5,  '202', 2, 'DELUXE',   220.00, 'AVAILABLE'),
    (6,  '203', 2, 'SUITE',    420.00, 'AVAILABLE'),
    (7,  '301', 3, 'STANDARD', 120.00, 'AVAILABLE'),
    (8,  '302', 3, 'DELUXE',   220.00, 'AVAILABLE'),
    (9,  '303', 3, 'SUITE',    420.00, 'AVAILABLE'),
    (10, '401', 4, 'STANDARD', 120.00, 'AVAILABLE'),
    (11, '402', 4, 'DELUXE',   220.00, 'AVAILABLE'),
    (12, '403', 4, 'SUITE',    420.00, 'AVAILABLE'),
    (13, '501', 5, 'STANDARD', 120.00, 'AVAILABLE'),
    (14, '502', 5, 'DELUXE',   220.00, 'AVAILABLE'),
    (15, '503', 5, 'SUITE',    420.00, 'AVAILABLE'),
    (16, '601', 6, 'STANDARD', 120.00, 'AVAILABLE'),
    (17, '602', 6, 'DELUXE',   220.00, 'AVAILABLE'),
    (18, '603', 6, 'SUITE',    420.00, 'AVAILABLE');
```

---

## HTML Templates (Thymeleaf)

### 19. fragments/layout.html

```html
<!DOCTYPE html>
<html lang="en" xmlns:th="http://www.thymeleaf.org">
<head th:fragment="head(title)">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="HOTELADMIN - Hotel Booking Management System">
    <title th:text="${title} + ' | HOTELADMIN'">HOTELADMIN</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" th:href="@{/css/style.css}" href="/css/style.css">
</head>
<body>

<header th:fragment="header(page)" class="navbar-wrap">
    <nav class="navbar">
        <a th:href="@{/}" href="/" class="brand" aria-label="HOTELADMIN home">
            <svg class="brand-logo" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
                <path d="M3 21h18" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                <rect x="5" y="4" width="14" height="17" rx="1" stroke="currentColor" stroke-width="1.6"/>
                <path d="M9 21v-4h6v4" stroke="currentColor" stroke-width="1.6"/>
                <path d="M9 8h2M13 8h2M9 12h2M13 12h2M9 16h2" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/>
            </svg>
            <span class="brand-name">HOTELADMIN</span>
        </a>

        <button class="nav-toggle" type="button" aria-label="Toggle navigation" aria-expanded="false">
            <span></span>
            <span></span>
            <span></span>
        </button>

        <ul class="nav-links">
            <li>
                <a th:href="@{/}" href="/" th:classappend="${page == 'dashboard'} ? 'active' : ''"
                   th:aria-current="${page == 'dashboard'} ? 'page' : null">Dashboard</a>
            </li>
            <li>
                <a th:href="@{/guests}" href="/guests" th:classappend="${page == 'guest'} ? 'active' : ''"
                   th:aria-current="${page == 'guest'} ? 'page' : null">Guest Management</a>
            </li>
            <li>
                <a th:href="@{/bookings}" href="/bookings" th:classappend="${page == 'booking'} ? 'active' : ''"
                   th:aria-current="${page == 'booking'} ? 'page' : null">Booking Management</a>
            </li>
        </ul>
    </nav>
</header>

<footer th:fragment="footer" class="footer">
    <p>&copy; <span th:text="${#temporals.format(#temporals.createNow(), 'yyyy')}">2026</span> HOTELADMIN &mdash; All rights reserved.</p>
</footer>

<script>
    (function () {
        var toggle = document.querySelector('.nav-toggle');
        var links = document.querySelector('.nav-links');
        if (!toggle || !links) {
            return;
        }
        function closeMenu() {
            var open = links.classList.contains('open');
            if (open) {
                links.classList.remove('open');
                toggle.classList.remove('open');
                toggle.setAttribute('aria-expanded', 'false');
            }
        }
        toggle.addEventListener('click', function () {
            var open = links.classList.toggle('open');
            toggle.classList.toggle('open', open);
            toggle.setAttribute('aria-expanded', open ? 'true' : 'false');
        });
        links.addEventListener('click', function (event) {
            if (event.target.closest('a')) {
                closeMenu();
            }
        });
        document.addEventListener('keydown', function (event) {
            if (event.key === 'Escape') {
                closeMenu();
            }
        });
    })();
</script>

</body>
</html>
```

---

### 20. index.html (Dashboard)

```html
<!DOCTYPE html>
<html lang="en" xmlns:th="http://www.thymeleaf.org">
<head th:replace="~{fragments/layout :: head('Dashboard')}"></head>
<body>

<header th:replace="~{fragments/layout :: header('dashboard')}"></header>

<main class="page-main">
    <section class="page-hero">
        <div class="hero-card">
            <span class="hero-eyebrow">Overview</span>
            <h1>Dashboard</h1>
            <p>Welcome to HOTELADMIN. Monitor occupancy, guests and reservations at a glance.</p>
        </div>
    </section>

    <section class="page-content">
        <div class="stat-grid">
            <article class="stat-card stat-gold">
                <div class="stat-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <circle cx="12" cy="8" r="4"/>
                        <path d="M4 21c0-4 3.6-6 8-6s8 2 8 6"/>
                    </svg>
                </div>
                <div>
                    <p class="stat-title">Total Guests</p>
                    <p class="stat-number" th:text="${stats.totalGuests()}">0</p>
                    <p class="stat-subtitle">All time registered</p>
                </div>
            </article>

            <article class="stat-card stat-blue">
                <div class="stat-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <rect x="3" y="5" width="18" height="16" rx="2"/>
                        <path d="M3 9h18M8 3v4M16 3v4"/>
                    </svg>
                </div>
                <div>
                    <p class="stat-title">Total Bookings</p>
                    <p class="stat-number" th:text="${stats.totalBookings()}">0</p>
                    <p class="stat-subtitle">Total reservations</p>
                </div>
            </article>

            <article class="stat-card stat-green">
                <div class="stat-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <circle cx="7.5" cy="17.5" r="4.5"/>
                        <path d="M11 14l7-7M15 6l3 3M18 3l3 3"/>
                    </svg>
                </div>
                <div>
                    <p class="stat-title">Available Rooms</p>
                    <p class="stat-number" th:text="${stats.availableRooms()}">0</p>
                    <p class="stat-subtitle">Ready to book</p>
                </div>
            </article>

            <article class="stat-card stat-purple">
                <div class="stat-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <rect x="2" y="8" width="20" height="12" rx="2"/>
                        <path d="M2 12h20"/>
                        <rect x="6" y="10" width="4" height="4" rx="1"/>
                    </svg>
                </div>
                <div>
                    <p class="stat-title">Occupied Rooms</p>
                    <p class="stat-number" th:text="${stats.occupiedRooms()}">0</p>
                    <p class="stat-subtitle">Currently in use</p>
                </div>
            </article>
        </div>

        <div class="dashboard-layout">
            <div class="dashboard-main">
                <div class="card">
                    <div class="card-header">
                        <h2 class="card-title">Recent Bookings</h2>
                    </div>
                    <div class="table-wrap">
                        <table class="table">
                            <thead>
                            <tr>
                                <th>Booking ID</th>
                                <th>Guest</th>
                                <th>Room</th>
                                <th>Check In</th>
                                <th>Status</th>
                            </tr>
                            </thead>
                            <tbody>
                            <tr th:each="b : ${stats.recentBookings()}">
                                <td><strong th:text="'BK-' + ${b.id}"></strong></td>
                                <td th:text="${b.guest.name}"></td>
                                <td th:text="${b.room.roomNumber}"></td>
                                <td th:text="${b.checkIn}"></td>
                                <td><span class="badge" th:classappend="'badge-' + ${#strings.toLowerCase(b.paymentStatus)}"
                                          th:text="${#strings.capitalize(b.paymentStatus)}"></span></td>
                            </tr>
                            </tbody>
                        </table>
                    </div>
                    <p class="empty-state" th:if="${#lists.isEmpty(stats.recentBookings())}">No recent bookings yet.</p>
                </div>
            </div>

            <aside class="dashboard-side">
                <div class="card">
                    <h2 class="card-title">Quick Actions</h2>
                    <div class="quick-actions">
                        <a class="btn btn-gold btn-block" th:href="@{/guests/add}">Register New Guest</a>
                        <a class="btn btn-navy btn-block" th:href="@{/bookings/add}">Create Booking</a>
                        <a class="btn btn-outline btn-block" th:href="@{/guests}">View Guests</a>
                    </div>
                </div>

                <div class="card">
                    <h2 class="card-title">Occupancy Rate</h2>
                    <p class="occupancy-percent" th:text="${#numbers.formatDecimal(stats.occupancyRate(), 1, 1)} + '%'">0%</p>
                    <div class="progress">
                        <div class="progress-fill" th:style="'width: ' + ${stats.occupancyRate()} + '%'"></div>
                    </div>
                    <p class="occupancy-text"
                       th:text="${stats.occupiedRooms() + ' of ' + (stats.availableRooms() + stats.occupiedRooms()) + ' rooms occupied'}">0 of 0 rooms occupied</p>
                </div>
            </aside>
        </div>
    </section>
</main>

<footer th:replace="~{fragments/layout :: footer}"></footer>

</body>
</html>
```

---

### 21. guest.html

```html
<!DOCTYPE html>
<html lang="en" xmlns:th="http://www.thymeleaf.org">
<head th:replace="~{fragments/layout :: head('Guest Management')}"></head>
<body>

<header th:replace="~{fragments/layout :: header('guest')}"></header>

<main class="page-main">
    <section class="page-hero">
        <div class="hero-card">
            <span class="hero-eyebrow">People</span>
            <h1>Guest Management</h1>
            <p>Register and Manage Hotel Guests</p>
        </div>
    </section>

    <section class="page-content">
        <p class="alert alert-error" th:if="${error}" th:text="${error}"></p>

        <div class="card">
            <div class="card-header">
                <h2 class="card-title" th:text="${guest.id != null} ? 'Edit Guest' : 'Guest Registration Form'">Guest Registration Form</h2>
            </div>

            <form th:action="${guest.id != null} ? @{/guests/update} : @{/guests/add}"
                  th:object="${guest}" method="post" novalidate>
                <div class="form-grid">
                    <div class="form-group">
                        <label for="name">Full Name <span class="required">*</span></label>
                        <input type="text" id="name" class="form-control" th:field="*{name}" placeholder="e.g. John Doe" autocomplete="off">
                        <span class="field-error" th:if="${#fields.hasErrors('name')}" th:errors="*{name}"></span>
                    </div>

                    <div class="form-group">
                        <label for="email">Email <span class="required">*</span></label>
                        <input type="email" id="email" class="form-control" th:field="*{email}" placeholder="e.g. john@example.com" autocomplete="off">
                        <span class="field-error" th:if="${#fields.hasErrors('email')}" th:errors="*{email}"></span>
                    </div>

                    <div class="form-group">
                        <label for="mobile">Mobile Number <span class="required">*</span></label>
                        <input type="tel" id="mobile" class="form-control" th:field="*{mobile}" placeholder="e.g. +1 555 0100" autocomplete="off">
                        <span class="field-error" th:if="${#fields.hasErrors('mobile')}" th:errors="*{mobile}"></span>
                    </div>

                    <div class="form-group">
                        <label for="passportNumber">Passport Number <span class="required">*</span></label>
                        <input type="text" id="passportNumber" class="form-control" th:field="*{passportNumber}" placeholder="e.g. AB1234567" autocomplete="off">
                        <span class="field-error" th:if="${#fields.hasErrors('passportNumber')}" th:errors="*{passportNumber}"></span>
                    </div>

                    <div class="form-group">
                        <label for="passportExpiry">Passport Expiry Date <span class="required">*</span></label>
                        <input type="date" id="passportExpiry" class="form-control" th:field="*{passportExpiry}">
                        <span class="field-error" th:if="${#fields.hasErrors('passportExpiry')}" th:errors="*{passportExpiry}"></span>
                    </div>

                    <div class="form-group">
                        <label for="country">Country <span class="required">*</span></label>
                        <input type="text" id="country" class="form-control" th:field="*{country}" placeholder="e.g. United States" autocomplete="off">
                        <span class="field-error" th:if="${#fields.hasErrors('country')}" th:errors="*{country}"></span>
                    </div>

                    <div class="form-group full">
                        <label for="specialRequest">Special Request</label>
                        <textarea id="specialRequest" class="form-control" th:field="*{specialRequest}" placeholder="Any special requests for the stay..."></textarea>
                        <span class="field-error" th:if="${#fields.hasErrors('specialRequest')}" th:errors="*{specialRequest}"></span>
                    </div>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-gold"
                            th:text="${guest.id != null} ? 'Update Guest' : 'Save Guest'">Save Guest</button>
                    <a th:if="${guest.id != null}" class="btn btn-outline" th:href="@{/guests}">Cancel</a>
                    <button type="reset" class="btn btn-outline">Reset</button>
                </div>
            </form>
        </div>

        <div class="card">
            <div class="card-header">
                <h2 class="card-title">Registered Guests <span class="count-chip" th:text="${#lists.size(guests)}">0</span></h2>
                <form th:action="@{/guests}" method="get" class="search-wrap" role="search">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true">
                        <circle cx="11" cy="11" r="7"/>
                        <path d="m20 20-3.5-3.5"/>
                    </svg>
                    <input type="search" name="keyword" class="form-control search-input"
                           placeholder="Search guests..." autocomplete="off" th:value="${param.keyword}">
                </form>
            </div>

            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr>
                        <th>Guest ID</th>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Mobile</th>
                        <th>Passport Number</th>
                        <th>Country</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <tr th:each="g : ${guests}">
                        <td><strong th:text="'G-' + ${g.id}"></strong></td>
                        <td th:text="${g.name}"></td>
                        <td th:text="${g.email}"></td>
                        <td th:text="${g.mobile}"></td>
                        <td th:text="${g.passportNumber}"></td>
                        <td th:text="${g.country}"></td>
                        <td class="actions-cell">
                            <a class="btn btn-sm btn-navy" th:href="@{/guests/edit/{id}(id=${g.id})}">Edit</a>
                            <a class="btn btn-sm btn-danger" th:href="@{/guests/delete/{id}(id=${g.id})}">Delete</a>
                        </td>
                    </tr>
                    </tbody>
                </table>
            </div>
            <p class="empty-state" th:if="${#lists.isEmpty(guests)}">No guests found.</p>
        </div>
    </section>
</main>

<footer th:replace="~{fragments/layout :: footer}"></footer>

</body>
</html>
```

---

### 22. booking.html

```html
<!DOCTYPE html>
<html lang="en" xmlns:th="http://www.thymeleaf.org">
<head th:replace="~{fragments/layout :: head('Booking Management')}"></head>
<body>

<header th:replace="~{fragments/layout :: header('booking')}"></header>

<main class="page-main">
    <section class="page-hero">
        <div class="hero-card">
            <span class="hero-eyebrow">Reservations</span>
            <h1>Booking Management</h1>
            <p>Manage Hotel Reservations</p>
        </div>
    </section>

    <section class="page-content">
        <div class="card">
            <div class="card-header">
                <h2 class="card-title" th:text="${booking.id != null} ? 'Edit Booking' : 'Booking Form'">Booking Form</h2>
            </div>

            <form th:action="${booking.id != null} ? @{/bookings/update} : @{/bookings/add}"
                  th:object="${booking}" method="post" novalidate>
                <div class="form-grid">
                    <div class="form-group">
                        <label for="guest">Guest <span class="required">*</span></label>
                        <select id="guest" class="form-control" th:field="*{guest.id}">
                            <option value="">Select guest...</option>
                            <option th:each="g : ${guests}" th:value="${g.id}" th:text="${g.name + ' (' + g.email + ')'}"></option>
                        </select>
                        <span class="field-error" th:if="${#fields.hasErrors('guest')}" th:errors="*{guest}"></span>
                    </div>

                    <div class="form-group">
                        <label for="room">Room <span class="required">*</span></label>
                        <select id="room" class="form-control" th:field="*{room.id}">
                            <option value="">Select room...</option>
                            <option th:each="r : ${availableRooms}" th:value="${r.id}"
                                    th:text="'Room ' + ${r.roomNumber} + ' - Floor ' + ${r.floor} + ' - ' + ${r.type} + ' - $' + ${#numbers.formatDecimal(r.price, 1, 2)}"></option>
                        </select>
                        <span class="field-error" th:if="${#fields.hasErrors('room')}" th:errors="*{room}"></span>
                    </div>

                    <div class="form-group">
                        <label for="paymentStatus">Payment Status <span class="required">*</span></label>
                        <select id="paymentStatus" class="form-control" th:field="*{paymentStatus}">
                            <option th:each="s : ${paymentStatuses}" th:value="${s}" th:text="${#strings.capitalize(s)}"></option>
                        </select>
                        <span class="field-error" th:if="${#fields.hasErrors('paymentStatus')}" th:errors="*{paymentStatus}"></span>
                    </div>

                    <div class="form-group">
                        <label for="checkIn">Check In <span class="required">*</span></label>
                        <input type="date" id="checkIn" class="form-control" th:field="*{checkIn}">
                        <span class="field-error" th:if="${#fields.hasErrors('checkIn')}" th:errors="*{checkIn}"></span>
                    </div>

                    <div class="form-group">
                        <label for="checkOut">Check Out <span class="required">*</span></label>
                        <input type="date" id="checkOut" class="form-control" th:field="*{checkOut}">
                        <span class="field-error" th:if="${#fields.hasErrors('checkOut')}" th:errors="*{checkOut}"></span>
                    </div>

                    <div class="form-group">
                        <label for="days">Number of Days</label>
                        <input type="text" id="days" class="form-control" readonly tabindex="-1"
                               th:value="${booking.days != null ? booking.days : 0}">
                    </div>

                    <div class="form-group">
                        <label for="amount">Amount</label>
                        <input type="text" id="amount" class="form-control" readonly tabindex="-1"
                               th:value="'$' + ${#numbers.formatDecimal(booking.amount != null ? booking.amount : 0, 1, 2)}">
                    </div>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-gold"
                            th:text="${booking.id != null} ? 'Update Booking' : 'Save Booking'">Save Booking</button>
                    <a th:if="${booking.id != null}" class="btn btn-outline" th:href="@{/bookings}">Cancel</a>
                    <button type="reset" class="btn btn-outline">Reset</button>
                </div>
            </form>
        </div>

        <div class="card">
            <div class="card-header">
                <h2 class="card-title">Booking History <span class="count-chip" th:text="${#lists.size(bookings)}">0</span></h2>
            </div>

            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr>
                        <th>Booking ID</th>
                        <th>Guest</th>
                        <th>Room</th>
                        <th>Floor</th>
                        <th>Check In</th>
                        <th>Check Out</th>
                        <th>Days</th>
                        <th>Amount</th>
                        <th>Payment Status</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <tr th:each="b : ${bookings}">
                        <td><strong th:text="'BK-' + ${b.id}"></strong></td>
                        <td th:text="${b.guest.name}"></td>
                        <td th:text="'Room ' + ${b.room.roomNumber}"></td>
                        <td th:text="${b.room.floor}"></td>
                        <td th:text="${b.checkIn}"></td>
                        <td th:text="${b.checkOut}"></td>
                        <td th:text="${b.days}"></td>
                        <td th:text="'$' + ${#numbers.formatDecimal(b.amount, 1, 2)}"></td>
                        <td><span class="badge" th:classappend="'badge-' + ${#strings.toLowerCase(b.paymentStatus)}"
                                  th:text="${#strings.capitalize(b.paymentStatus)}"></span></td>
                        <td class="actions-cell">
                            <a class="btn btn-sm btn-navy" th:href="@{/bookings/edit/{id}(id=${b.id})}">Edit</a>
                            <a class="btn btn-sm btn-danger" th:href="@{/bookings/delete/{id}(id=${b.id})}">Delete</a>
                        </td>
                    </tr>
                    </tbody>
                </table>
            </div>
            <p class="empty-state" th:if="${#lists.isEmpty(bookings)}">No bookings found.</p>
        </div>
    </section>
</main>

<footer th:replace="~{fragments/layout :: footer}"></footer>

</body>
</html>
```

---

## CSS

### 23. style.css

```css
:root {
    --navy: #1B2A4A;
    --navy-dark: #14203A;
    --gold: #C9A227;
    --gold-light: #E3C25B;
    --white: #FFFFFF;
    --text: #2A3342;
    --muted: #6B7280;
    --border: #E6E9F0;
    --shadow-soft: 0 8px 24px rgba(27, 42, 74, 0.08);
    --shadow-nav: 0 2px 10px rgba(0, 0, 0, 0.25);
    --radius: 16px;
    --radius-pill: 999px;
    --nav-height: 64px;
    --font-main: 'Poppins', sans-serif;
    --space-1: 8px;
    --space-2: 12px;
    --space-3: 16px;
    --space-4: 20px;
    --space-5: 24px;
    --space-6: 32px;
    --space-7: 40px;
    --space-8: 48px;
    --shadow-hover: 0 12px 28px rgba(27, 42, 74, 0.14);
    --shadow-nav-mobile: 0 10px 24px rgba(0, 0, 0, 0.3);
    --success: #2E7D5B;
    --success-soft: #E2F3EA;
    --info: #2E6F95;
    --info-soft: #E3F0F7;
    --danger: #B23A3A;
    --danger-soft: #FBE3E3;
    --warn: #A97F0C;
    --warn-soft: #FBF3DC;
    --purple: #7A5FA8;
    --purple-soft: #EFE9F7;
    --focus-ring: 0 0 0 4px rgba(201, 162, 39, 0.28);
}

* {
    box-sizing: border-box;
    margin: 0;
    padding: 0;
}

html {
    scroll-behavior: smooth;
}

body {
    font-family: var(--font-main);
    background: var(--white);
    color: var(--text);
    line-height: 1.6;
    display: flex;
    flex-direction: column;
    min-height: 100vh;
}

a {
    text-decoration: none;
    color: inherit;
}

ul {
    list-style: none;
}

.navbar-wrap {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    z-index: 100;
    background: var(--navy);
    box-shadow: var(--shadow-nav);
}

.navbar {
    height: var(--nav-height);
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 24px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 24px;
}

.brand {
    display: flex;
    align-items: center;
    gap: 10px;
    color: var(--gold);
}

.brand-logo {
    width: 30px;
    height: 30px;
    color: var(--gold);
}

.brand-name {
    font-weight: 700;
    font-size: 1.15rem;
    letter-spacing: 1px;
    color: var(--white);
}

.nav-links {
    display: flex;
    align-items: center;
    gap: 8px;
}

.nav-links a {
    display: inline-block;
    padding: 8px 16px;
    border-radius: var(--radius-pill);
    color: rgba(255, 255, 255, 0.85);
    font-weight: 500;
    font-size: 0.925rem;
    transition: color 0.2s ease, background-color 0.2s ease;
}

.nav-links a:hover {
    color: var(--white);
    background: rgba(255, 255, 255, 0.1);
}

.nav-links a.active {
    color: var(--navy);
    background: var(--gold);
    font-weight: 600;
    box-shadow: 0 2px 8px rgba(201, 162, 39, 0.4);
}

.nav-toggle {
    display: none;
    flex-direction: column;
    justify-content: center;
    gap: 5px;
    width: 42px;
    height: 42px;
    padding: 10px;
    background: transparent;
    border: 1px solid rgba(255, 255, 255, 0.3);
    border-radius: 8px;
    cursor: pointer;
}

.nav-toggle span {
    display: block;
    height: 2px;
    width: 100%;
    background: var(--gold);
    border-radius: 2px;
    transition: transform 0.2s ease, opacity 0.2s ease;
}

.nav-toggle.open span:nth-child(1) {
    transform: translateY(7px) rotate(45deg);
}

.nav-toggle.open span:nth-child(2) {
    opacity: 0;
}

.nav-toggle.open span:nth-child(3) {
    transform: translateY(-7px) rotate(-45deg);
}

.page-main {
    flex: 1;
    padding-top: var(--nav-height);
}

.page-hero {
    max-width: 1120px;
    margin: 0 auto;
    padding: 40px 24px;
}

.hero-card {
    background: var(--white);
    border: 1px solid var(--border);
    border-left: 4px solid var(--gold);
    border-radius: var(--radius);
    box-shadow: var(--shadow-soft);
    padding: 32px;
}

.hero-eyebrow {
    display: inline-block;
    color: var(--gold);
    font-size: 0.75rem;
    font-weight: 600;
    letter-spacing: 2px;
    text-transform: uppercase;
    margin-bottom: 6px;
}

.hero-card h1 {
    color: var(--navy);
    font-size: 1.75rem;
    font-weight: 700;
    margin-bottom: 8px;
}

.hero-card p {
    color: var(--muted);
    font-size: 0.975rem;
    max-width: 640px;
}

.footer {
    margin-top: auto;
    background: var(--navy);
    border-top: 3px solid var(--gold);
    color: rgba(255, 255, 255, 0.75);
    text-align: center;
    padding: 16px 24px;
    font-size: 0.875rem;
}

@media (max-width: 768px) {
    .nav-toggle {
        display: flex;
    }

    .nav-links {
        position: absolute;
        top: var(--nav-height);
        left: 0;
        right: 0;
        flex-direction: column;
        align-items: stretch;
        gap: 4px;
        padding: 12px 24px 20px;
        background: var(--navy-dark);
        border-top: 1px solid rgba(255, 255, 255, 0.1);
        max-height: 0;
        overflow: hidden;
        opacity: 0;
        visibility: hidden;
        transition: max-height 0.3s ease, opacity 0.3s ease, visibility 0.3s ease;
    }

    .nav-links.open {
        max-height: 320px;
        opacity: 1;
        visibility: visible;
    }

    .nav-links a {
        display: block;
        text-align: center;
        padding: 12px 16px;
        border-radius: 10px;
    }

    .nav-links a.active {
        border-radius: var(--radius-pill);
    }

    .page-hero {
        padding: 24px 16px;
    }

    .hero-card {
        padding: 24px;
    }

    .hero-card h1 {
        font-size: 1.5rem;
    }
}

@media (max-width: 480px) {
    .brand-name {
        font-size: 1rem;
    }
}

.page-content {
    max-width: 1120px;
    margin: 0 auto;
    padding: 0 24px 48px;
}

.card {
    background: var(--white);
    border: 1px solid var(--border);
    border-radius: var(--radius);
    box-shadow: var(--shadow-soft);
    padding: 24px;
}

.card + .card {
    margin-top: 24px;
}

.card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
    flex-wrap: wrap;
    margin-bottom: 16px;
}

.card-title {
    color: var(--navy);
    font-size: 1.15rem;
    font-weight: 600;
}

.card-header .card-title {
    margin-bottom: 0;
}

.count-chip {
    display: inline-block;
    background: var(--gold);
    color: var(--navy);
    border-radius: var(--radius-pill);
    padding: 2px 10px;
    font-size: 0.75rem;
    font-weight: 600;
    margin-left: 6px;
    vertical-align: middle;
}

.stat-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    margin-bottom: 32px;
}

.stat-card {
    background: var(--white);
    border: 1px solid var(--border);
    border-top: 4px solid var(--stat-color, var(--gold));
    border-radius: var(--radius);
    box-shadow: var(--shadow-soft);
    padding: 22px 24px;
    display: flex;
    align-items: center;
    gap: 16px;
}

.stat-gold {
    --stat-color: var(--gold);
    --stat-soft: #FBF3DC;
}

.stat-blue {
    --stat-color: #2E6F95;
    --stat-soft: #E3F0F7;
}

.stat-green {
    --stat-color: #2E7D5B;
    --stat-soft: #E2F3EA;
}

.stat-purple {
    --stat-color: #7A5FA8;
    --stat-soft: #EFE9F7;
}

.stat-icon {
    flex-shrink: 0;
    width: 54px;
    height: 54px;
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: var(--stat-soft, #E3F0F7);
    color: var(--stat-color, var(--navy));
}

.stat-icon svg {
    width: 26px;
    height: 26px;
}

.stat-title {
    color: var(--muted);
    font-size: 0.8rem;
    font-weight: 600;
    letter-spacing: 1px;
    text-transform: uppercase;
}

.stat-number {
    color: var(--navy);
    font-size: 2rem;
    font-weight: 700;
    line-height: 1.15;
}

.stat-subtitle {
    color: var(--muted);
    font-size: 0.75rem;
}

.dashboard-layout {
    display: grid;
    grid-template-columns: 1fr 320px;
    gap: 24px;
    align-items: start;
}

.dashboard-side {
    display: flex;
    flex-direction: column;
    gap: 24px;
}

.quick-actions {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.occupancy-percent {
    color: var(--navy);
    font-size: 2.4rem;
    font-weight: 700;
    line-height: 1.2;
    margin-bottom: 12px;
}

.occupancy-text {
    color: var(--muted);
    font-size: 0.85rem;
    margin-top: 10px;
}

.progress {
    height: 14px;
    background: var(--border);
    border-radius: var(--radius-pill);
    overflow: hidden;
}

.progress-fill {
    height: 100%;
    width: 0;
    border-radius: var(--radius-pill);
    background: linear-gradient(90deg, var(--gold), var(--gold-light));
    transition: width 0.6s ease;
}

.table-wrap {
    overflow-x: auto;
}

.table {
    width: 100%;
    border-collapse: collapse;
    font-size: 0.875rem;
}

.table th {
    text-align: left;
    padding: 12px 14px;
    background: var(--navy);
    color: var(--white);
    font-weight: 600;
    font-size: 0.72rem;
    letter-spacing: 1px;
    text-transform: uppercase;
    white-space: nowrap;
}

.table th:first-child {
    border-radius: 10px 0 0 0;
}

.table th:last-child {
    border-radius: 0 10px 0 0;
}

.table td {
    padding: 14px;
    border-bottom: 1px solid var(--border);
    white-space: nowrap;
}

.table tbody tr {
    transition: background-color 0.15s ease;
}

.table tbody tr:hover {
    background: #F7F9FC;
}

.table tbody tr:last-child td {
    border-bottom: none;
}

.badge {
    display: inline-block;
    padding: 4px 12px;
    border-radius: var(--radius-pill);
    font-size: 0.72rem;
    font-weight: 600;
    white-space: nowrap;
}

.badge-confirmed {
    background: #E2F3EA;
    color: #2E7D5B;
}

.badge-pending {
    background: #FBF3DC;
    color: #A97F0C;
}

.badge-checked-in {
    background: #E3F0F7;
    color: #2E6F95;
}

.badge-cancelled {
    background: #FBE3E3;
    color: #B23A3A;
}

.badge-completed {
    background: #EFE9F7;
    color: #7A5FA8;
}

.btn {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 10px 20px;
    border: none;
    border-radius: 10px;
    font-family: var(--font-main);
    font-size: 0.875rem;
    font-weight: 600;
    cursor: pointer;
    transition: background-color 0.2s ease, color 0.2s ease, box-shadow 0.2s ease, transform 0.1s ease;
}

.btn:active {
    transform: translateY(1px);
}

.btn-gold {
    background: var(--gold);
    color: var(--navy);
}

.btn-gold:hover {
    background: var(--gold-light);
    box-shadow: 0 4px 12px rgba(201, 162, 39, 0.35);
}

.btn-navy {
    background: var(--navy);
    color: var(--white);
}

.btn-navy:hover {
    background: var(--navy-dark);
    box-shadow: 0 4px 12px rgba(27, 42, 74, 0.3);
}

.btn-danger {
    background: #B23A3A;
    color: var(--white);
}

.btn-danger:hover {
    background: #9A2F2F;
    box-shadow: 0 4px 12px rgba(178, 58, 58, 0.3);
}

.btn-outline {
    background: transparent;
    color: var(--navy);
    border: 1.5px solid var(--navy);
}

.btn-outline:hover {
    background: rgba(27, 42, 74, 0.06);
}

.btn-block {
    width: 100%;
}

.btn-sm {
    padding: 7px 14px;
    font-size: 0.8rem;
    border-radius: 8px;
}

.btn + .btn {
    margin-left: 8px;
}

.form-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 20px;
}

.form-group {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.form-group.full {
    grid-column: 1 / -1;
}

.form-group label {
    font-weight: 600;
    font-size: 0.85rem;
    color: var(--navy);
}

.form-group label .required {
    color: var(--gold);
}

.form-control {
    font-family: var(--font-main);
    font-size: 0.9rem;
    padding: 11px 14px;
    border: 1px solid var(--border);
    border-radius: 10px;
    background: #FBFCFE;
    color: var(--text);
    width: 100%;
    transition: border-color 0.2s ease, box-shadow 0.2s ease, background-color 0.2s ease;
}

.form-control:focus {
    outline: none;
    border-color: var(--gold);
    box-shadow: 0 0 0 3px rgba(201, 162, 39, 0.15);
    background: var(--white);
}

textarea.form-control {
    resize: vertical;
    min-height: 90px;
}

.form-control.invalid {
    border-color: #B23A3A;
    background: #FFF7F7;
}

.form-control.invalid:focus {
    box-shadow: 0 0 0 3px rgba(178, 58, 58, 0.12);
}

.field-error {
    color: #B23A3A;
    font-size: 0.75rem;
    font-weight: 500;
    min-height: 1em;
}

.alert {
    border-radius: var(--radius);
    padding: 12px 16px;
    font-size: 0.875rem;
    font-weight: 500;
    margin-bottom: 20px;
}

.alert-error {
    color: var(--danger);
    background: var(--danger-soft);
    border: 1px solid rgba(178, 58, 58, 0.35);
    border-left: 4px solid var(--danger);
}

.form-actions {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    margin-top: 8px;
}

.search-wrap {
    position: relative;
}

.search-wrap svg {
    position: absolute;
    left: 12px;
    top: 50%;
    transform: translateY(-50%);
    width: 18px;
    height: 18px;
    color: var(--muted);
    pointer-events: none;
}

.search-input {
    padding-left: 38px;
}

.empty-state {
    text-align: center;
    color: var(--muted);
    padding: 24px;
    font-size: 0.875rem;
}

.modal-overlay {
    position: fixed;
    inset: 0;
    background: rgba(20, 32, 58, 0.55);
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 24px;
    z-index: 200;
    opacity: 0;
    visibility: hidden;
    transition: opacity 0.25s ease, visibility 0.25s ease;
}

.modal-overlay.show {
    opacity: 1;
    visibility: visible;
}

.modal {
    background: var(--white);
    border-radius: var(--radius);
    box-shadow: 0 20px 50px rgba(20, 32, 58, 0.35);
    padding: 28px;
    width: 100%;
    max-width: 400px;
    transform: translateY(12px);
    transition: transform 0.25s ease;
}

.modal-overlay.show .modal {
    transform: translateY(0);
}

.modal-icon {
    width: 52px;
    height: 52px;
    border-radius: 50%;
    background: #FBE3E3;
    color: #B23A3A;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 14px;
}

.modal h3 {
    color: var(--navy);
    font-size: 1.15rem;
    font-weight: 600;
    margin-bottom: 8px;
}

.modal p {
    color: var(--muted);
    font-size: 0.875rem;
    margin-bottom: 20px;
}

.modal-actions {
    display: flex;
    gap: 12px;
    justify-content: flex-end;
}

.toast {
    position: fixed;
    bottom: 24px;
    right: 24px;
    z-index: 300;
    background: var(--navy);
    color: var(--white);
    padding: 14px 20px;
    border-radius: 12px;
    border-left: 4px solid var(--gold);
    box-shadow: var(--shadow-soft);
    font-size: 0.875rem;
    max-width: 320px;
    opacity: 0;
    transform: translateY(12px);
    visibility: hidden;
    transition: opacity 0.3s ease, transform 0.3s ease, visibility 0.3s ease;
}

.toast.show {
    opacity: 1;
    transform: translateY(0);
    visibility: visible;
}

@media (max-width: 992px) {
    .stat-grid {
        grid-template-columns: repeat(2, 1fr);
    }

    .dashboard-layout {
        grid-template-columns: 1fr;
    }
}

@media (max-width: 640px) {
    .stat-grid {
        grid-template-columns: 1fr;
    }

    .form-grid {
        grid-template-columns: 1fr;
    }

    .page-content {
        padding: 0 16px 40px;
    }

    .card {
        padding: 20px;
    }
}

.nav-links a {
    position: relative;
}

.nav-links a:not(.active)::after {
    content: '';
    position: absolute;
    left: 16px;
    right: 16px;
    bottom: 4px;
    height: 2px;
    background: var(--gold);
    border-radius: 2px;
    transform: scaleX(0);
    transform-origin: left;
    transition: transform 0.25s ease;
}

.nav-links a:not(.active):hover::after,
.nav-links a:not(.active):focus-visible::after {
    transform: scaleX(1);
}

.nav-links.open {
    box-shadow: var(--shadow-nav-mobile);
}

.nav-toggle:focus-visible,
.nav-links a:focus-visible {
    outline: none;
    box-shadow: var(--focus-ring);
}

.hero-card,
.stat-card {
    transition: transform 0.25s ease, box-shadow 0.25s ease, border-color 0.25s ease;
}

.stat-card:hover {
    transform: translateY(-4px);
    box-shadow: var(--shadow-hover);
}

.hero-card:hover {
    transform: translateY(-2px);
    box-shadow: var(--shadow-hover);
}

.card {
    transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.card:hover {
    border-color: rgba(201, 162, 39, 0.45);
}

.card-title {
    display: flex;
    align-items: center;
    gap: 10px;
}

.card-title::before {
    content: '';
    flex-shrink: 0;
    width: 4px;
    height: 1.1em;
    background: var(--gold);
    border-radius: 2px;
}

.btn {
    will-change: transform;
}

.btn:focus-visible {
    outline: none;
    box-shadow: var(--focus-ring);
}

.btn:hover {
    transform: translateY(-1px);
}

.btn:active {
    transform: translateY(1px);
}

.btn:disabled {
    opacity: 0.55;
    cursor: not-allowed;
    transform: none;
    box-shadow: none;
}

.btn-gold {
    background-image: linear-gradient(135deg, var(--gold) 0%, var(--gold-light) 100%);
}

.btn-gold:hover {
    background-image: linear-gradient(135deg, var(--gold-light) 0%, #EFD476 100%);
}

.badge {
    box-shadow: inset 0 0 0 1px rgba(27, 42, 74, 0.06);
}

.badge-paid {
    background: var(--success-soft);
    color: var(--success);
}

.badge-failed {
    background: var(--danger-soft);
    color: var(--danger);
}

.badge-refunded {
    background: var(--purple-soft);
    color: var(--purple);
}

.table {
    min-width: 640px;
}

.table td strong {
    color: var(--navy);
}

.form-control[readonly] {
    background: #F1F3F7;
    color: var(--muted);
    cursor: default;
}

.form-control[readonly]:focus {
    border-color: var(--border);
    box-shadow: none;
}

.form-control:disabled {
    opacity: 0.6;
    cursor: not-allowed;
}

.form-control::placeholder {
    color: #A6B0BF;
}

select.form-control {
    appearance: none;
    -webkit-appearance: none;
    background-image: url("data:image/svg+xml;utf8,<svg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 24 24' fill='none' stroke='%231B2A4A' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'><path d='m6 9 6 6 6-6'/></svg>");
    background-repeat: no-repeat;
    background-position: right 12px center;
    background-size: 16px;
    padding-right: 40px;
    cursor: pointer;
}

select.form-control:focus {
    border-color: var(--gold);
    box-shadow: 0 0 0 3px rgba(201, 162, 39, 0.15);
}

@media (max-width: 992px) {
    .form-grid {
        gap: 16px;
    }
}

@media (max-width: 640px) {
    .form-actions .btn {
        flex: 1 1 auto;
        min-width: 120px;
    }

    .toast {
        left: 20px;
        right: 20px;
        bottom: 20px;
        max-width: none;
        text-align: center;
    }
}

@media (max-width: 480px) {
    .form-actions .btn {
        flex-basis: 100%;
    }

    .stat-number {
        font-size: 1.6rem;
    }

    .card-header {
        flex-direction: column;
        align-items: stretch;
    }

    .search-wrap {
        width: 100%;
    }

    .modal {
        padding: 22px;
    }
}

@media (prefers-reduced-motion: reduce) {
    html {
        scroll-behavior: auto;
    }

    *,
    *::before,
    *::after {
        transition: none !important;
        animation: none !important;
    }
}
```

---

## pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.1.0</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>
    <groupId>com.example</groupId>
    <artifactId>HotelBookingSystem</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>HotelBookingSystem</name>
    <description>HotelBookingSystem</description>
    <url/>
    <licenses>
        <license/>
    </licenses>
    <developers>
        <developer/>
    </developers>
    <scm>
        <connection/>
        <developerConnection/>
        <tag/>
        <url/>
    </scm>
    <properties>
        <java.version>21</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-thymeleaf</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-thymeleaf-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <executions>
                    <execution>
                        <id>default-compile</id>
                        <phase>compile</phase>
                        <goals>
                            <goal>compile</goal>
                        </goals>
                        <configuration>
                            <annotationProcessorPaths>
                                <path>
                                    <groupId>org.projectlombok</groupId>
                                    <artifactId>lombok</artifactId>
                                </path>
                            </annotationProcessorPaths>
                        </configuration>
                    </execution>
                    <execution>
                        <id>default-testCompile</id>
                        <phase>test-compile</phase>
                        <goals>
                            <goal>testCompile</goal>
                        </goals>
                        <configuration>
                            <annotationProcessorPaths>
                                <path>
                                    <groupId>org.projectlombok</groupId>
                                    <artifactId>lombok</artifactId>
                                </path>
                            </annotationProcessorPaths>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>

</project>
```

---

*All source code for the HotelBookingSystem project.*
