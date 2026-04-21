package com.example.carrental.repository;

import com.example.carrental.model.Booking;
import com.example.carrental.model.BookingStatus;
import com.example.carrental.model.Car;
import com.example.carrental.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByCustomer(Customer customer);

    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    Page<Booking> findByCustomer(Customer customer, Pageable pageable);

    List<Booking> findByCarsContaining(Car car);

    @Query("""
    SELECT b FROM Booking b JOIN b.cars c
    WHERE c.id = :carId
      AND b.status = 'PENDING_DEPOSIT'
""")
    Optional<Booking> findPendingDepositBookingByCarId(@Param("carId") Long carId);
    @Query("""
    SELECT b FROM Booking b JOIN b.cars c
    WHERE c.id = :carId
      AND b.status = 'PENDING_PAYMENT'
""")
    Optional<Booking> findPendingPaymentBookingByCarId(@Param("carId") Long carId);

    Optional<Object> findByCars_IdAndStatus(Long carId, BookingStatus bookingStatus);
}
