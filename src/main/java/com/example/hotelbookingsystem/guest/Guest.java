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
