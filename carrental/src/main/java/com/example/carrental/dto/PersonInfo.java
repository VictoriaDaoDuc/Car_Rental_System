package com.example.carrental.dto;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersonInfo {
    private String fullName;
    private LocalDate birthDate;
    private String phone;
    private String email;
    private String nationalId;
    private String drivingLicense;
    private String address;
}
