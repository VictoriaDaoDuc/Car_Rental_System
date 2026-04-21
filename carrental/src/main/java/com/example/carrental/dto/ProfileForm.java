package com.example.carrental.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class ProfileForm {

    @NotBlank(message = "ME003: This field is required.")
    private String name;

    @NotBlank(message = "ME003: This field is required.")
    @Email(message = "ME002: Please enter a valid email address.")
    private String email;

    @NotBlank(message = "ME003: This field is required.")
    private String phone;

    @NotBlank(message = "ME003: This field is required.")
    private String address;

    private String nationalId;
    private String drivingLicense;
    private String dob;

}
