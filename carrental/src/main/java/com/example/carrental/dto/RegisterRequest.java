package com.example.carrental.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "ME003: This field is required.")
    private String name;

    @NotBlank(message = "ME003: This field is required.")
    @Email(message = "ME002: Please enter a valid email address.")
    private String email;

    @NotBlank(message = "ME003: This field is required.")
    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "ME007: Please enter a valid phone number.")
    private String phone;

    @NotBlank(message = "ME003: This field is required.")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{7,}$",
            message = "ME014: Password must contain at least one number, one numeral, and seven characters.")
    private String password;

    @NotBlank(message = "ME003: This field is required.")
    private String confirmPassword;

    @NotBlank(message = "ME003: This field is required.")
    private String accountType;

    @AssertTrue(message = "ME003: This field is required.")
    private boolean agreeTerms;
}
