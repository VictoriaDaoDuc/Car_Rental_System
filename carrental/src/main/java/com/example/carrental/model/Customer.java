package com.example.carrental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private LocalDate dob;
    private String nationalId;
    private String phone;
    private String email;
    private String address;
    private String drivingLicense;
    private Double wallet;
    @OneToMany(mappedBy = "customer",cascade = CascadeType.ALL)
    private List<Booking> bookingList;
    @NotBlank(message = "ME003: This field is required.")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{6,}$",
            message = "ME006: Password must include uppercase, lowercase, number, and at least 6 characters."
    )
    private String password;
    private String role="ROLE_CUSTOMER";
}
