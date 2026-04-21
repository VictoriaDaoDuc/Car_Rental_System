package com.example.carrental.controller;

import com.example.carrental.model.Booking;
import com.example.carrental.model.Car;
import com.example.carrental.model.Customer;
import com.example.carrental.model.Feedback;
import com.example.carrental.repository.BookingRepository;
import com.example.carrental.repository.CarRepository;
import com.example.carrental.repository.CustomerRepository;
import com.example.carrental.repository.FeedbackRepository;
import com.example.carrental.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/customer/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    @PostMapping("/{bookingId}")

    public ResponseEntity<String> submitFeedback(@PathVariable Long bookingId,
                                                 @RequestParam int ratings,
                                                 @RequestParam String content,
                                                 Principal principal) {
        try {
            feedbackService.addFeedback(bookingId, ratings, content, principal.getName());
            return ResponseEntity.ok("Feedback submitted successfully.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
