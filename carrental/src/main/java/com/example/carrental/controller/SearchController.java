package com.example.carrental.controller;

import com.example.carrental.dto.CarSearchResultDTO;
import com.example.carrental.dto.SearchForm;
import com.example.carrental.model.Car;
import com.example.carrental.model.Customer;
import com.example.carrental.model.Owner;
import com.example.carrental.repository.CarRepository;
import com.example.carrental.repository.CustomerRepository;
import com.example.carrental.repository.OwnerRepository;
import com.example.carrental.service.FeedbackService;
import com.example.carrental.utils.SecurityUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
//rating và ảnh xe xử lí sau
@Controller
@RequiredArgsConstructor
@RequestMapping("/customer")
public class SearchController {

    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;
    private final OwnerRepository ownerRepository;
    private final FeedbackService feedbackService;

    @PostMapping("/search")
    public String processSearch(@ModelAttribute SearchForm searchForm, HttpSession session, Model model) {
        prepareHeader(model);
        model.addAttribute("searchForm", searchForm);
        session.setAttribute("searchForm", searchForm);
        model.addAttribute("viewMode", "thumbnail");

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
            model.addAttribute("errorReturn", "ME010: Drop-off date time must be later than Pick-up date time, please try again.");
            hasError = true;
        }

        if (hasError) return "search-result";

        List<Car> cars = carRepository.searchAvailableCars(
                searchForm.getAddress(),
                searchForm.getPickupDateTime(),
                searchForm.getReturnDateTime()
        );

        if (cars.isEmpty()) {
            model.addAttribute("message", "ME011: No cars match your credentials, please try again.");
        } else {
            List<CarSearchResultDTO> results = cars.stream().map(car -> {
                CarSearchResultDTO dto = new CarSearchResultDTO();
                dto.setId(car.getId());
                dto.setBrand(car.getBrand());
                dto.setModel(car.getModel());
                dto.setAddress(car.getAddress());
                dto.setStatus(car.getStatus().name());
                dto.setImage("default-car.jpg");
                dto.setRating(feedbackService.getAverageRating(car));
                dto.setCompletedBookings(0);
                return dto;
            }).toList();

            model.addAttribute("cars", results);
        }

        return "search-result";
    }


    @PostMapping("/search/view")
    public String switchView(@RequestParam String viewMode,
                             @ModelAttribute SearchForm searchForm,
                             HttpSession session,
                             Model model) {
        prepareHeader(model);
        session.setAttribute("searchForm", searchForm);
        model.addAttribute("searchForm", searchForm);
        model.addAttribute("viewMode", viewMode);

        List<Car> cars = carRepository.searchAvailableCars(
                searchForm.getAddress(),
                searchForm.getPickupDateTime(),
                searchForm.getReturnDateTime()
        );

        if (cars.isEmpty()) {
            model.addAttribute("message", "ME011: No cars match your credentials, please try again.");
        } else {
            List<CarSearchResultDTO> results = cars.stream().map(car -> {
                CarSearchResultDTO dto = new CarSearchResultDTO();
                dto.setId(car.getId());
                dto.setBrand(car.getBrand());
                dto.setModel(car.getModel());
                dto.setAddress(car.getAddress());
                dto.setStatus(car.getStatus().name());
                dto.setImage("default-car.jpg");
                dto.setRating(feedbackService.getAverageRating(car));
                dto.setCompletedBookings(0);
                return dto;
            }).toList();

            model.addAttribute("cars", results);
        }

        return "search-result";
    }


    private void prepareHeader(Model model) {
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
    }
}

