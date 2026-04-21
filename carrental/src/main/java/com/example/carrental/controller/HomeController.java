package com.example.carrental.controller;

import com.example.carrental.dto.SearchForm;
import com.example.carrental.model.Car;
import com.example.carrental.model.Customer;
import com.example.carrental.model.Owner;
import com.example.carrental.repository.CarRepository;
import com.example.carrental.repository.CustomerRepository;
import com.example.carrental.repository.OwnerRepository;
import com.example.carrental.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;
    private final OwnerRepository ownerRepository;

    @GetMapping("/")
    public String showHome(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String role = SecurityUtil.getCurrentUserRole();
        boolean isGuest = SecurityUtil.isGuest();
        String displayName = "Guest";

        if (!isGuest) {
            String email = auth.getName();
            if ("CUSTOMER".equals(role)) {
                displayName = customerRepository.findByEmail(email)
                        .map(Customer::getName)
                        .orElse("Customer");
            } else if ("OWNER".equals(role)) {
                displayName = ownerRepository.findByEmail(email)
                        .map(Owner::getName)
                        .orElse("Owner");
            }
        }

        model.addAttribute("username", displayName);
        model.addAttribute("role", role);
        model.addAttribute("isGuest", isGuest);

        if ("CUSTOMER".equals(role)) {
            model.addAttribute("searchForm", new SearchForm());
        }

        return "home";
    }


    @PostMapping("/")
    public String processSearch(@ModelAttribute SearchForm searchForm, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String role = SecurityUtil.getCurrentUserRole();
        boolean isGuest = SecurityUtil.isGuest();
        String displayName = isGuest ? "Guest" : auth.getName();

        if (!isGuest) {
            String email = auth.getName();
            if ("CUSTOMER".equals(role)) {
                displayName = customerRepository.findByEmail(email)
                        .map(Customer::getName)
                        .orElse("Customer");
            } else if ("OWNER".equals(role)) {
                displayName = ownerRepository.findByEmail(email)
                        .map(Owner::getName)
                        .orElse("Owner");
            }
        }

        model.addAttribute("role", role);
        model.addAttribute("isGuest", isGuest);
        model.addAttribute("username", displayName);
        model.addAttribute("searchForm", searchForm);

        boolean hasError = false;

        if (searchForm.getAddress() == null || searchForm.getAddress().isBlank()) {
            model.addAttribute("errorLocation", "ME007: Please enter location");
            hasError = true;
        }

        if (searchForm.getPickupDateTime() == null) {
            model.addAttribute("errorPickup", "ME008: Please enter pick up date and time");
            hasError = true;
        }

        if (searchForm.getReturnDateTime() == null) {
            model.addAttribute("errorReturn", "ME009: Please enter drop-off date and time");
            hasError = true;
        } else if (searchForm.getPickupDateTime() != null &&
                searchForm.getReturnDateTime().isBefore(searchForm.getPickupDateTime())) {
            model.addAttribute("errorReturn", "ME009: Drop-off must be later than pick-up");
            hasError = true;
        }

        if (hasError) {
            return "home";
        }

        List<Car> results = carRepository.searchAvailableCars(
                searchForm.getAddress(),
                searchForm.getPickupDateTime(),
                searchForm.getReturnDateTime()
        );

        if (results.isEmpty()) {
            model.addAttribute("message", "ME011: No cars match your credentials, please try again.");
        } else {
            model.addAttribute("cars", results);
        }

        return "home";
    }


}
