package com.example.carrental.service;

import com.example.carrental.dto.PersonInfo;
import com.example.carrental.dto.SearchForm;
import com.example.carrental.model.*;
import com.example.carrental.repository.BookingRepository;
import com.example.carrental.repository.CarRepository;
import com.example.carrental.repository.CustomerRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;
    private final WalletService walletService;

    public Booking createBooking(Long carId, String email, SearchForm searchForm,
                                 String renterName, LocalDate renterBirthDate, String renterPhone, String renterEmail, String renterNationalId, String renterDrivingLicense, String renterAddress,
                                 String driverName, LocalDate driverBirthDate, String driverPhone, String driverEmail, String driverNationalId, String driverDrivingLicense, String driverAddress,
                                 String paymentMethod) {

        String bookingNo = generateBookingNumber(LocalDate.now());

        Customer customer = customerRepository.findByEmail(email).orElseThrow();
        Car car = carRepository.findById(carId).orElseThrow();

        if (car.getStatus() == CarStatus.STOPPED) {
            throw new IllegalStateException("This car is stopped and cannot be booked.");
        }

        if (car.getStatus() == CarStatus.BOOKED) {
            throw new IllegalStateException("This car is already booked.");
        }

        double deposit = car.getReposit();
        BookingStatus status;

        Owner owner = carRepository.findOwnerByCarId(carId);

        if (paymentMethod.equalsIgnoreCase("wallet")) {
            if (walletService.payDeposit(customer, deposit, carId, bookingNo)) {
                walletService.receiveDeposit(owner, deposit, carId, bookingNo);
                status = BookingStatus.CONFIRMED;
            } else {
                throw new IllegalStateException("Insufficient wallet balance. Please top-up and try again.");
            }
        } else if (paymentMethod.equalsIgnoreCase("cash") || paymentMethod.equalsIgnoreCase("bank_transfer")) {
            status = BookingStatus.PENDING_DEPOSIT;
        } else {
            status = BookingStatus.CANCELLED;
        }

        Booking booking = Booking.builder()
                .bookingNo(bookingNo)
                .startDateTime(searchForm.getPickupDateTime())
                .endDateTime(searchForm.getReturnDateTime())
                .paymentMethod(paymentMethod).status(status)
                .createdAt(LocalDateTime.now()).customer(customer).cars(new ArrayList<>(Collections.singletonList(car)))
                .renterInfo(PersonInfo.builder()
                        .fullName(renterName)
                        .birthDate(renterBirthDate)
                        .phone(renterPhone)
                        .email(renterEmail)
                        .nationalId(renterNationalId)
                        .drivingLicense(renterDrivingLicense)
                        .address(renterAddress).build())
                .driverInfo(PersonInfo.builder()
                        .fullName(driverName)
                        .birthDate(driverBirthDate)
                        .phone(driverPhone)
                        .email(driverEmail)
                        .nationalId(driverNationalId)
                        .drivingLicense(driverDrivingLicense)
                        .address(driverAddress).build())
                .build();
        //Set car status
        car.setStatus(CarStatus.BOOKED);

        carRepository.save(car);
        return bookingRepository.save(booking);
    }

    public Booking findByIdAndVerifyOwner(Long id, Customer customer) {
        Optional<Booking> booking = bookingRepository.findById(id);

        if (booking.isEmpty()) {
            throw new EntityNotFoundException("Booking not found with id: " + id);
        }

        if (!booking.get().getCustomer().getId().equals(customer.getId())) {
            throw new AccessDeniedException("You do not have permission to access this booking.");
        }

        return booking.get();
    }

    private String generateBookingNumber(LocalDate bookingDate) {
        String datePrefix = bookingDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long countToday = bookingRepository.countByCreatedAtBetween(bookingDate.atStartOfDay(), bookingDate.plusDays(1).atStartOfDay());
        String sequence = String.format("%04d", countToday + 1);
        return datePrefix + "-" + sequence;
    }

    public Page<Booking> findBookingsByCustomer(Customer customer, int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(sortBy).descending());
        return bookingRepository.findByCustomer(customer, pageable);
    }

    public void confirmPickup(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
        booking.setStatus(BookingStatus.IN_PROGRESS);
        bookingRepository.save(booking);
    }

    public void returnCar(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
        booking.setStatus(BookingStatus.PENDING_PAYMENT);

        for (Car car : booking.getCars()) {
            car.setStatus(CarStatus.AVAILABLE);
            carRepository.save(car);
        }

        bookingRepository.save(booking);
    }

    public void cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
        booking.setStatus(BookingStatus.CANCELLED);

        for (Car car : booking.getCars()) {
            car.setStatus(CarStatus.AVAILABLE);
            carRepository.save(car);
        }

        bookingRepository.save(booking);
    }

    public void save(Booking booking) {
        bookingRepository.save(booking);
    }

    public Page<Booking> findAllBookings(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(sortBy).descending());
        return bookingRepository.findAll(pageable);
    }

    public void confirmDeposit(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
        booking.setStatus(BookingStatus.CONFIRMED);

        for (Car car : booking.getCars()) {
            car.setStatus(CarStatus.BOOKED);
            carRepository.save(car);
        }

        bookingRepository.save(booking);
    }

    public void confirmDepositByCar(Long carId) {
        Booking booking = bookingRepository.findPendingDepositBookingByCarId(carId)
                .orElseThrow(() -> new IllegalStateException("No pending deposit booking for this car"));

        confirmDeposit(booking.getId());
    }

    public void confirmPayment(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
        booking.setStatus(BookingStatus.COMPLETED);

        for (Car car : booking.getCars()) {
            car.setStatus(CarStatus.AVAILABLE);
            carRepository.save(car);
        }

        bookingRepository.save(booking);
    }

    public void confirmPaymentByCar(Long carId) {
        Booking booking = bookingRepository.findPendingPaymentBookingByCarId(carId)
                .orElseThrow(() -> new IllegalStateException("No pending payment booking for this car"));

        confirmPayment(booking.getId());
    }

    public boolean shouldShowConfirmDepositButton(Long carId) {
        return bookingRepository.findByCars_IdAndStatus(carId, BookingStatus.PENDING_DEPOSIT).isPresent();
    }

    public boolean shouldShowConfirmPaymentButton(Long carId) {
        return bookingRepository.findByCars_IdAndStatus(carId, BookingStatus.PENDING_PAYMENT).isPresent();
    }
    public Customer getCustomerByBookingId(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .map(Booking::getCustomer)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + bookingId));
    }
    public Booking getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + bookingId));
    }
    public Car getCarByBookingId(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .map(booking -> {
                    List<Car> cars = booking.getCars();
                    if (cars != null && !cars.isEmpty()) {
                        return cars.get(0); // lấy xe đầu tiên
                    }
                    throw new RuntimeException("No cars found for booking id: " + bookingId);
                })
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + bookingId));
    }

}

