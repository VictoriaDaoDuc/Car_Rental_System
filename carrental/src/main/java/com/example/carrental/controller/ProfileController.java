package com.example.carrental.controller;

import com.example.carrental.dto.ProfileForm;
import com.example.carrental.model.Customer;
import com.example.carrental.model.Owner;
import com.example.carrental.repository.CustomerRepository;
import com.example.carrental.repository.OwnerRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.LocalDate;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final CustomerRepository customerRepo;
    private final OwnerRepository ownerRepo;

    @GetMapping("/profile/edit")
    public String showEditForm(Model model, Principal principal) {
        String email = principal.getName();

        ProfileForm form = new ProfileForm();

        if (customerRepo.findByEmail(email).isPresent()) {
            Customer customer = customerRepo.findByEmail(email).get();
            form.setName(customer.getName());
            form.setEmail(customer.getEmail());
            form.setPhone(customer.getPhone());
            form.setAddress(customer.getAddress());
            form.setDob(customer.getDob() != null ? customer.getDob().toString() : "");
            form.setNationalId(customer.getNationalId());
            form.setDrivingLicense(customer.getDrivingLicense());
            model.addAttribute("userType", "customer");
        } else if (ownerRepo.findByEmail(email).isPresent()) {
            Owner owner = ownerRepo.findByEmail(email).get();
            form.setName(owner.getName());
            form.setEmail(owner.getEmail());
            form.setPhone(owner.getPhone());
            form.setAddress(owner.getAddress());
            form.setDob(owner.getDob() != null ? owner.getDob().toString() : "");
            form.setNationalId(owner.getNationalId());
            form.setDrivingLicense(owner.getDrivingLicense());
            model.addAttribute("userType", "owner");
        } else {
            return "redirect:/login";
        }

        model.addAttribute("profileForm", form);
        return "account/edit-profile";
    }

    @PostMapping("/profile/edit")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileForm form,
                                BindingResult result,
                                @RequestParam("userType") String userType,
                                Principal principal,
                                Model model) {

        if (result.hasErrors()) {
            model.addAttribute("userType", userType);
            return "account/edit-profile";
        }

        String email = principal.getName();

        if ("customer".equals(userType)) {
            Customer customer = customerRepo.findByEmail(email).orElseThrow();
            customer.setName(form.getName());
            customer.setPhone(form.getPhone());
            customer.setAddress(form.getAddress());
            customer.setDob(LocalDate.parse(form.getDob()));
            customer.setNationalId(form.getNationalId());
            customer.setDrivingLicense(form.getDrivingLicense());
            customerRepo.save(customer);
        } else {
            Owner owner = ownerRepo.findByEmail(email).orElseThrow();
            owner.setName(form.getName());
            owner.setPhone(form.getPhone());
            owner.setAddress(form.getAddress());
            owner.setDob(LocalDate.parse(form.getDob()));
            owner.setNationalId(form.getNationalId());
            owner.setDrivingLicense(form.getDrivingLicense());
            ownerRepo.save(owner);
        }

        model.addAttribute("success", "Profile updated successfully.");
        model.addAttribute("profileForm", form);
        model.addAttribute("userType", userType);
        return "account/edit-profile";
    }
}



