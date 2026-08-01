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
