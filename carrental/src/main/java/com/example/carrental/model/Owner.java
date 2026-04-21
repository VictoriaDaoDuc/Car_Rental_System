package com.example.carrental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalDate;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Owner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private LocalDate dob;
    private String nationalId;
    private String phone;

    @NotBlank(message = "ME003: This field is required.")
    @Email(message = "ME002: Please enter a valid email address.")
    @Column(unique = true)
    private String email;

    private String address;
    private String drivingLicense;
    private Double wallet;
    @NotBlank(message = "ME003: This field is required.")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{6,}$",
            message = "ME006: Password must include uppercase, lowercase, number, and at least 6 characters."
    )
    private String password;
    private String role = "ROLE_OWNER";
}
