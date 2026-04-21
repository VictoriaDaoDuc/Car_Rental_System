package com.example.carrental.controller;

import com.example.carrental.repository.CustomerRepository;
import com.example.carrental.repository.OwnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ForgotPasswordController {

    private final CustomerRepository customerRepo;
    private final OwnerRepository ownerRepo;

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "account/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email, RedirectAttributes redirectAttributes) {
        boolean exists = customerRepo.findByEmail(email.trim().toLowerCase()).isPresent()
                || ownerRepo.findByEmail(email.trim().toLowerCase()).isPresent();

        if (!exists) {
            redirectAttributes.addFlashAttribute("error", "ME015: The email address you’ve entered does not exist. Please try again");
            return "redirect:/forgot-password";
        }

        redirectAttributes.addFlashAttribute("message", "If this email address exists, we'll send an email with the link to reset your password.");

        return "redirect:/reset-password?email=" + email.trim().toLowerCase();
    }
}

