package com.example.carrental.controller;

import com.example.carrental.model.Booking;
import com.example.carrental.model.BookingStatus;
import com.example.carrental.model.Car;
import com.example.carrental.model.Customer;
import com.example.carrental.repository.CustomerRepository;
import com.example.carrental.service.BookingService;
import com.example.carrental.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@RequestMapping("/customer/my-bookings")
public class MyBookingController {

    private final BookingService bookingService;
    private final CustomerRepository customerRepository;
    private final WalletService walletService;


    @GetMapping
    public String viewMyBookings(@RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "id") String sort,
                                 Principal principal,
                                 Model model) {

        String email = principal.getName();
        Customer customer = customerRepository.findByEmail(email).orElseThrow();

        int pageSize = 5;
        Page<Booking> bookingsPage = bookingService.findBookingsByCustomer(customer, page, pageSize, sort);

        model.addAttribute("bookings", bookingsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookingsPage.getTotalPages());

        return "my-bookings";
    }

    @GetMapping("/{id}")
    public String showEditBooking(@PathVariable Long id, Principal principal, Model model) {
        Customer customer = customerRepository.findByEmail(principal.getName()).orElseThrow();
        Booking booking = bookingService.findByIdAndVerifyOwner(id, customer);
        Car car = booking.getCars() != null && !booking.getCars().isEmpty()
                ? booking.getCars().get(0)
                : null;


        long rentalDays = ChronoUnit.DAYS.between(
                booking.getStartDateTime().toLocalDate(),
                booking.getEndDateTime().toLocalDate()
        );
        double total = car.getBasePrice() * rentalDays;

        List<BookingStatus> lockedStatuses = List.of(
                BookingStatus.IN_PROGRESS,
                BookingStatus.PENDING_PAYMENT,
                BookingStatus.COMPLETED,
                BookingStatus.CANCELLED
        );
        boolean isLocked = lockedStatuses.contains(booking.getStatus());

        List<String> selectedFunctions = splitToList(car.getAdditionalFunctions());
        List<String> selectedTerms = splitToList(car.getTermsOfUse());
        model.addAttribute("selectedFunctions", selectedFunctions);
        model.addAttribute("selectedTerms", selectedTerms);
        model.addAttribute("isLocked", isLocked);
        model.addAttribute("total", total);
        model.addAttribute("rentalDays", rentalDays);
        model.addAttribute("car", car);
        model.addAttribute("booking", booking);
        model.addAttribute("customer", customer);
        return "edit-booking";
    }

    @PostMapping("/{id}/update-info")
    public String updateBookingInfo(@PathVariable Long id,
                                    @RequestParam String renterName,
                                    @RequestParam String renterBirthDate,
                                    @RequestParam String renterPhone,
                                    @RequestParam String renterEmail,
                                    @RequestParam String renterNationalId,
                                    @RequestParam String renterDrivingLicense,
                                    @RequestParam String renterAddress,
                                    @RequestParam String driverName,
                                    @RequestParam String driverBirthDate,
                                    @RequestParam String driverPhone,
                                    @RequestParam String driverEmail,
                                    @RequestParam String driverNationalId,
                                    @RequestParam String driverDrivingLicense,
                                    @RequestParam String driverAddress,
                                    Principal principal,
                                    RedirectAttributes redirectAttributes) {

        Customer customer = customerRepository.findByEmail(principal.getName()).orElseThrow();
        Booking booking = bookingService.findByIdAndVerifyOwner(id, customer);

        if (List.of(
                BookingStatus.IN_PROGRESS,
                BookingStatus.PENDING_PAYMENT,
                BookingStatus.COMPLETED,
                BookingStatus.CANCELLED
        ).contains(booking.getStatus())) {
            redirectAttributes.addFlashAttribute("error", "Cannot update this booking.");
            return "redirect:/customer/my-bookings/" + id;
        }

        booking.getRenterInfo().setFullName(renterName);
        booking.getRenterInfo().setBirthDate(LocalDate.parse(renterBirthDate));
        booking.getRenterInfo().setPhone(renterPhone);
        booking.getRenterInfo().setEmail(renterEmail);
        booking.getRenterInfo().setNationalId(renterNationalId);
        booking.getRenterInfo().setDrivingLicense(renterDrivingLicense);
        booking.getRenterInfo().setAddress(renterAddress);

        booking.getDriverInfo().setFullName(driverName);
        booking.getDriverInfo().setBirthDate(LocalDate.parse(driverBirthDate));
        booking.getDriverInfo().setPhone(driverPhone);
        booking.getDriverInfo().setEmail(driverEmail);
        booking.getDriverInfo().setNationalId(driverNationalId);
        booking.getDriverInfo().setDrivingLicense(driverDrivingLicense);
        booking.getDriverInfo().setAddress(driverAddress);

        bookingService.save(booking);
        redirectAttributes.addFlashAttribute("success", "Booking information updated successfully.");
        return "redirect:/customer/my-bookings/" + id;
    }


    @GetMapping("/{id}/pickup")
    public String confirmPickup(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        bookingService.confirmPickup(id);
        redirectAttributes.addFlashAttribute("success", "Pickup confirmed successfully.");
        return "redirect:/customer/my-bookings";
    }

    @GetMapping("/{id}/return")
    public String returnCar(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        Customer customer = customerRepository.findByEmail(principal.getName()).orElseThrow();
        Booking booking = bookingService.findByIdAndVerifyOwner(id, customer);
        Car car = booking.getCars() != null && !booking.getCars().isEmpty()
                ? booking.getCars().get(0)
                : null;

        if (car == null) {
            redirectAttributes.addFlashAttribute("error", "Car information not found.");
            return "redirect:/customer/my-bookings";
        }

        long rentalDays = ChronoUnit.DAYS.between(
                booking.getStartDateTime().toLocalDate(),
                booking.getEndDateTime().toLocalDate()
        );
        double totalAmount = car.getBasePrice() * rentalDays;
        double deposit = car.getReposit();

        if (totalAmount > deposit) {

            double remaining = totalAmount - deposit;
            boolean success = walletService.offsetFinalPayment(customer, booking, totalAmount, deposit);

            if (!success) {
                redirectAttributes.addFlashAttribute("error", "Insufficient wallet balance to complete return.");
                return "redirect:/customer/my-bookings/" + id;
            }
            redirectAttributes.addFlashAttribute("success", "Car returned. " + remaining + " VND deducted from your wallet.");
        } else if (totalAmount < deposit) {

            double refund = deposit - totalAmount;
            walletService.offsetFinalPayment(customer, booking, totalAmount, deposit);

            redirectAttributes.addFlashAttribute("success", "Car returned. " + refund + " VND refunded to your wallet.");
        } else {
            redirectAttributes.addFlashAttribute("success", "Car returned. No additional payment or refund required.");
        }

        booking.setStatus(BookingStatus.COMPLETED);
        bookingService.save(booking);
        return "redirect:/customer/my-bookings/" + id;
    }


    @GetMapping("/{id}/cancel")
    public String cancelBooking(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        bookingService.cancelBooking(id);
        //Tìm customer
        Customer customer = bookingService.getCustomerByBookingId(id);
        //tìm reposit
        Car car = bookingService.getCarByBookingId(id);
        //tìm booking
        Booking booking = bookingService.getBookingById(id);
        walletService.refundDeposit(customer,car.getReposit(),booking);
        redirectAttributes.addFlashAttribute("success", "Booking cancelled successfully.");
        return "redirect:/customer/my-bookings/" + id;
    }

    private List<String> splitToList(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .collect(Collectors.toList());
    }
}
