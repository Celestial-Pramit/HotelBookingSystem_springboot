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
