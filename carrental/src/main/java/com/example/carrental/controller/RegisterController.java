package com.example.carrental.controller;

import com.example.carrental.dto.RegisterRequest;
import com.example.carrental.model.Customer;
import com.example.carrental.model.Owner;
import com.example.carrental.repository.CustomerRepository;
import com.example.carrental.repository.OwnerRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class RegisterController {

    private final CustomerRepository customerRepo;
    private final OwnerRepository ownerRepo;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "account/register";
    }

    @PostMapping("/register")
    public String processRegister(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                                  BindingResult result,
                                  Model model) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            result.rejectValue("confirmPassword", null, "ME005: Password and Confirm password don’t match. Please try again.");
        }

        boolean emailExists = customerRepo.findByEmail(request.getEmail()).isPresent()
                || ownerRepo.findByEmail(request.getEmail()).isPresent();

        if (emailExists) {
            result.rejectValue("email", null, "ME004: Email already existed. Please try another email.");
        }

        if (result.hasErrors()) {
            return "account/register";
        }

        if ("CUSTOMER".equals(request.getAccountType())) {
            Customer customer = Customer.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .phone(request.getPhone())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .role("ROLE_CUSTOMER")
                    .build();
            customerRepo.save(customer);
        } else {
            Owner owner = Owner.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .phone(request.getPhone())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .role("ROLE_OWNER")
                    .build();
            ownerRepo.save(owner);
        }

        model.addAttribute("success", "Account created successfully. You can now log in.");
        return "account/register";
    }

}

