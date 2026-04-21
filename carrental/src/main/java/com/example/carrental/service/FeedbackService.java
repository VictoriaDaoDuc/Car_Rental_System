package com.example.carrental.service;

import com.example.carrental.model.Booking;
import com.example.carrental.model.Car;
import com.example.carrental.model.Customer;
import com.example.carrental.model.Feedback;
import com.example.carrental.repository.BookingRepository;
import com.example.carrental.repository.CustomerRepository;
import com.example.carrental.repository.FeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final BookingRepository bookingRepository;
    private final FeedbackRepository feedbackRepository;
    private final CustomerRepository customerRepository;

    public double getAverageRating(Car car) {
        List<Booking> bookings = bookingRepository.findByCarsContaining(car);

        List<Feedback> feedbacks = bookings.stream()
                .map(Booking::getFeedback)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (feedbacks.isEmpty()) {
            return 0.0;
        }

        return feedbacks.stream()
                .mapToInt(Feedback::getRatings)
                .average()
                .orElse(0.0);
    }

    public void addFeedback(Long bookingId, int ratings, String content, String customerEmail) {
        Customer customer = customerRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        if (!booking.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalStateException("You are not allowed to rate this booking");
        }

        if (!"Completed".equals(booking.getStatus())) {
            throw new IllegalStateException("Only completed bookings can be rated");
        }

        if (booking.getFeedback() != null) {
            throw new IllegalStateException("Feedback already submitted");
        }

        Feedback feedback = Feedback.builder()
                .ratings(ratings)
                .content(content)
                .dateTime(LocalDateTime.now())
                .booking(booking)
                .build();

        booking.setFeedback(feedback);
        bookingRepository.save(booking);
    }
}

