package com.example.carrental.controller;

import com.example.carrental.dto.CarSearchResultDTO;
import com.example.carrental.dto.SearchForm;
import com.example.carrental.model.Booking;
import com.example.carrental.model.Car;
import com.example.carrental.model.Customer;
import com.example.carrental.repository.CarRepository;
import com.example.carrental.repository.CustomerRepository;
import com.example.carrental.service.BookingService;
import com.example.carrental.service.FeedbackService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/customer/rent")
public class BookingController {

    private final BookingService bookingService;
    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;
    private final FeedbackService feedbackService;

    @GetMapping
    public String showBookingPage(@RequestParam Long carId,
                                  HttpSession session,
                                  Principal principal,
                                  Model model) {
        SearchForm searchForm = (SearchForm) session.getAttribute("searchForm");
        if (searchForm == null) {
            return "redirect:/search";
        }

        Car car = carRepository.findById(carId).orElseThrow();
        Customer customer = customerRepository.findByEmail(principal.getName()).orElseThrow();

        CarSearchResultDTO overview = new CarSearchResultDTO();
        overview.setId(car.getId());
        overview.setBrand(car.getBrand());
        overview.setModel(car.getModel());
        overview.setAddress(car.getAddress());
        overview.setStatus(car.getStatus().name());
        overview.setImage("default-car.jpg");
        overview.setRating(feedbackService.getAverageRating(car));
        overview.setCompletedBookings(car.getBookingList() != null ? car.getBookingList().size() : 0);

        model.addAttribute("car", car);
        model.addAttribute("overview", overview);
        model.addAttribute("customer", customer);
        model.addAttribute("searchForm", searchForm);
        long days = ChronoUnit.DAYS.between(searchForm.getPickupDateTime(), searchForm.getReturnDateTime());
        double total = car.getBasePrice() * days;

        model.addAttribute("days", days);
        model.addAttribute("total", total);

        System.out.println(searchForm);
        return "booking-car";
    }



    @PostMapping("/confirm")
    public String confirmBooking(@RequestParam Long carId,
                                 @RequestParam String renterName,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate renterBirthDate,
                                 @RequestParam String renterPhone,
                                 @RequestParam String renterEmail,
                                 @RequestParam String renterNationalId,
                                 @RequestParam String renterDrivingLicense,
                                 @RequestParam String renterAddress,
                                 @RequestParam String driverName,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate driverBirthDate,
                                 @RequestParam String driverPhone,
                                 @RequestParam String driverEmail,
                                 @RequestParam String driverNationalId,
                                 @RequestParam String driverDrivingLicense,
                                 @RequestParam String driverAddress,
                                 @RequestParam String paymentMethod,
                                 Principal principal,
                                 HttpSession session,
                                 Model model) {

        SearchForm searchForm = (SearchForm) session.getAttribute("searchForm");
        if (searchForm == null) {
            return "redirect:/search";
        }

        Booking booking = bookingService.createBooking(
                carId, principal.getName(), searchForm,
                renterName, renterBirthDate, renterPhone, renterEmail, renterNationalId, renterDrivingLicense, renterAddress,
                driverName, driverBirthDate, driverPhone, driverEmail, driverNationalId, driverDrivingLicense, driverAddress,
                paymentMethod
        );

        model.addAttribute("bookingNo", booking.getBookingNo());
        model.addAttribute("car", booking.getCars().get(0));
        model.addAttribute("searchForm", searchForm);

        session.removeAttribute("searchForm");

        return "redirect:/";
    }

}

