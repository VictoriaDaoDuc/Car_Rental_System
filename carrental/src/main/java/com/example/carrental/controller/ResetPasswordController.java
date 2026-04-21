package com.example.carrental.controller;

import com.example.carrental.model.Customer;
import com.example.carrental.model.Owner;
import com.example.carrental.repository.CustomerRepository;
import com.example.carrental.repository.OwnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class ResetPasswordController {

    private final CustomerRepository customerRepo;
    private final OwnerRepository ownerRepo;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/reset-password")
    public String showResetForm(@RequestParam("email") String email, Model model) {
        model.addAttribute("email", email);
        return "account/reset-password";
    }

    @PostMapping("/reset-password")
    public String processReset(@RequestParam("email") String email,
                               @RequestParam("newPassword") String newPassword,
                               @RequestParam("confirmPassword") String confirmPassword,
                               RedirectAttributes redirectAttributes) {

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "ME005: Password and Confirm password don’t match. Please try again.");
            return "redirect:/reset-password?email=" + email;
        }

        Optional<Customer> customerOpt = customerRepo.findByEmail(email);
        Optional<Owner> ownerOpt = ownerRepo.findByEmail(email);

        if (customerOpt.isPresent()) {
            Customer customer = customerOpt.get();
            customer.setPassword(passwordEncoder.encode(newPassword));
            customerRepo.save(customer);
        } else if (ownerOpt.isPresent()) {
            Owner owner = ownerOpt.get();
            owner.setPassword(passwordEncoder.encode(newPassword));
            ownerRepo.save(owner);
        }

        redirectAttributes.addFlashAttribute("message", "Password reset successfully. You can now log in.");
        return "redirect:/login";
    }

}
