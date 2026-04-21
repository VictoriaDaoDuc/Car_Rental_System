package com.example.carrental.service;

import com.example.carrental.model.BookingStatus;
import com.example.carrental.model.Car;
import com.example.carrental.model.CarStatus;
import com.example.carrental.repository.BookingRepository;
import com.example.carrental.repository.CarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class CarService {
    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    public void stopCar(Long id, UserDetails owner) {
        Car car = carRepository.findById(id).orElseThrow();
        if (!car.getOwner().getEmail().equalsIgnoreCase(owner.getUsername())) {
            throw new AccessDeniedException("Not your car");
        }
        if (car.getStatus() == CarStatus.BOOKED) {
            throw new IllegalStateException("Car is currently booked");
        }
        car.setStatus(CarStatus.STOPPED);
        carRepository.save(car);
    }
}
