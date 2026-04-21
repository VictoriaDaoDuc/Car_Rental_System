package com.example.carrental.controller;

import com.example.carrental.dto.CarSearchResultDTO;
import com.example.carrental.model.Car;
import com.example.carrental.model.CarStatus;
import com.example.carrental.model.Owner;
import com.example.carrental.repository.CarRepository;
import com.example.carrental.repository.OwnerRepository;
import com.example.carrental.service.BookingService;
import com.example.carrental.service.FeedbackService;
import com.example.carrental.utils.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class CarController {

    private final CarRepository carRepository;
    private final OwnerRepository ownerRepository;
    private final FeedbackService feedbackService;
    private final BookingService bookingService;

    //View car details
    @GetMapping("/car/{id}")
    public String viewCarDetail(@PathVariable Long id, Model model) {
        Car car = carRepository.findById(id).orElseThrow();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String role = SecurityUtil.getCurrentUserRole();
        CarSearchResultDTO overview = new CarSearchResultDTO();
        overview.setId(car.getId());
        overview.setBrand(car.getBrand());
        overview.setModel(car.getModel());
        overview.setAddress(car.getAddress());
        overview.setStatus(car.getStatus().name());
        overview.setImage("default-car.jpg");
        overview.setRating(feedbackService.getAverageRating(car));
        overview.setCompletedBookings(car.getBookingList() != null ? car.getBookingList().size() : 0);

        List<String> selectedFunctions = splitToList(car.getAdditionalFunctions());
        List<String> terms = splitToList(car.getTermsOfUse());

        boolean showConfirmDeposit = bookingService.shouldShowConfirmDepositButton(id);
        model.addAttribute("showConfirmDeposit", showConfirmDeposit);
        boolean showConfirmPayment = bookingService.shouldShowConfirmPaymentButton(id);
        model.addAttribute("showConfirmPayment", showConfirmPayment);
        

        model.addAttribute("overview", overview);
        model.addAttribute("car", car);
        model.addAttribute("selectedFunctions", selectedFunctions);
        model.addAttribute("terms", terms);
        model.addAttribute("role", role);


        return "car-detail";
    }

    @GetMapping("/owner/cars/add")
    public String showAddCarForm(Model model) {
        model.addAttribute("carForm", new Car());
        return "add-car";
    }

    @PostMapping("/owner/cars/add")
    public String submitAddCar(@ModelAttribute Car carForm,
                               @AuthenticationPrincipal UserDetails userDetails) {
        Owner owner = ownerRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Owner not found"));
        carForm.setOwner(owner);
        if (carForm.getLicensePlate() != null) {
            carForm.setLicensePlate(carForm.getLicensePlate().trim().toUpperCase());
        }
        if (carForm.getImages() == null || carForm.getImages().isBlank()) {
            carForm.setImages("/images/default-car.png");
        }
        System.out.println("success");
        carRepository.save(carForm);
        return "redirect:/owner/cars";
    }

    @GetMapping("/owner/cars")
    public String listMyCars(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        List<Car> cars = carRepository.findByOwner_Email(userDetails.getUsername());

        Set<Long> notiIds = cars.stream()
                .filter(c -> {
                    Long id = c.getId();
                    boolean showConfirmDeposit = bookingService.shouldShowConfirmDepositButton(id);
                    boolean showConfirmPayment = bookingService.shouldShowConfirmPaymentButton(id);
                    return showConfirmDeposit || showConfirmPayment; // OR
                })
                .map(Car::getId)
                .collect(Collectors.toSet());

        model.addAttribute("cars", cars);
        model.addAttribute("notiIds", notiIds);
        return "my-cars";
    }

    @InitBinder("car")
    public void initBinder(WebDataBinder binder) {
        binder.setAllowedFields(
                // Step 2 (Details)
                "mileage",
                "fuelConsumption",
                "address",
                "description",
                "additionalFunctions",
                "images",
                // Step 3 (Pricing & Terms)
                "basePrice",
                "reposit",
                "termsOfUse"
        );
    }

    @GetMapping("/owner/cars/{id}/edit")
    public String showEditCar(@PathVariable Long id,
                              Model model,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes ra) {
        Car car = carRepository.findById(id).orElse(null);
        if (car == null) {
            ra.addFlashAttribute("error", "Car not found");
            return "redirect:/owner/cars";
        }
        if (!isOwnedByCurrentUser(car, userDetails)) {
            ra.addFlashAttribute("error", "You are not allowed to edit this car");
            return "redirect:/owner/cars";
        }
        int bookingSize = car.getBookingList() != null ? car.getBookingList().size() : 0;
        Double star = feedbackService.getAverageRating(car);
//        boolean showConfirmDeposit = bookingService.shouldShowConfirmDepositButton(id);
//        model.addAttribute("showConfirmDeposit", showConfirmDeposit);
        model.addAttribute("star", star);
        model.addAttribute("bookingSize", bookingSize);
        model.addAttribute("carForm", car);
        return "edit-car";
    }

    @PostMapping("/owner/cars/{id}")
    public String submitEditCar(@PathVariable Long id,
                                @ModelAttribute("car") Car incoming,
                                @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes ra,
                                Model model) {

        Car existing = carRepository.findById(id).orElse(null);
        if (existing == null) {
            ra.addFlashAttribute("error", "Car not found");
            return "redirect:/owner/cars";
        }
        if (!isOwnedByCurrentUser(existing, userDetails)) {
            ra.addFlashAttribute("error", "You are not allowed to edit this car");
            return "redirect:/owner/cars";
        }

        // Step 2
        existing.setMileage(incoming.getMileage());
        existing.setFuelConsumption(incoming.getFuelConsumption());
        existing.setAddress(normalizeAddress(incoming.getAddress()));// street, ward, district, city
        existing.setDescription(incoming.getDescription());
        existing.setAdditionalFunctions(normalizeCsv(incoming.getAdditionalFunctions()));
        if (incoming.getImages() != null && !incoming.getImages().isBlank()) {
            existing.setImages(incoming.getImages());
        }

        // Step 3
        existing.setBasePrice(incoming.getBasePrice());
        existing.setReposit(incoming.getReposit());
        existing.setTermsOfUse(normalizeCsv(incoming.getTermsOfUse()));


        carRepository.save(existing);

        ra.addFlashAttribute("success", "Car updated successfully");
        return "redirect:/owner/cars";
    }
    @PostMapping("/owner/updateStatus")
    public String updateStatus(@RequestParam Long carId,
                               @RequestParam CarStatus status,
                               @AuthenticationPrincipal UserDetails owner) {
        Car car = carRepository.findById(carId).orElseThrow();
        if (!car.getOwner().getEmail().equalsIgnoreCase(owner.getUsername())) {
            throw new AccessDeniedException("Not your car");
        }
        if (car.getStatus() == CarStatus.BOOKED) {
            throw new IllegalStateException("Car is currently booked");
        }
        car.setStatus(status);
        carRepository.save(car);
        return "redirect:/owner/cars/"+carId+"/edit";
    }
    @PostMapping("/owner/cars/{id}/deposit")
    public String confirmDepositByCar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        bookingService.confirmDepositByCar(id);
        redirectAttributes.addFlashAttribute("success","Confirm deposit successfully");
        return "redirect:/owner/cars";
    }
    @PostMapping("/owner/cars/{id}/payment")
    public String confirmPaymentByCar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        bookingService.confirmPaymentByCar(id);
        redirectAttributes.addFlashAttribute("success","Confirm payment successfully");
        return "redirect:/owner/cars";
    }

    private boolean isOwnedByCurrentUser(Car car, UserDetails userDetails) {
        if (car == null || car.getOwner() == null || userDetails == null) return false;
        String email = userDetails.getUsername();
        return email != null && email.equalsIgnoreCase(car.getOwner().getEmail());
    }


    private String normalizeAddress(String raw) {
        if (raw == null) return null;
        List<String> parts = splitToList(raw).stream()
                .map(s -> s.replaceAll("\\s+", " ").trim())
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        return String.join(", ", parts);
    }

    private String normalizeCsv(String raw) {
        if (raw == null) return null;
        Set<String> uniq = new LinkedHashSet<>();
        for (String s : splitToList(raw)) {
            String t = s.replaceAll("\\s+", " ").trim();
            if (!t.isEmpty()) uniq.add(t);
        }
        return String.join(", ", uniq);
    }

    private List<String> splitToList(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .collect(Collectors.toList());
    }
}