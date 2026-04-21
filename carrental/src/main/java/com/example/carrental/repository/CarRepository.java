package com.example.carrental.repository;

import com.example.carrental.model.Car;
import com.example.carrental.model.Owner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {
    @Query("""
                SELECT c FROM Car c
                WHERE c.status NOT IN (com.example.carrental.model.CarStatus.BOOKED, com.example.carrental.model.CarStatus.STOPPED)
                  AND LOWER(c.address) LIKE LOWER(CONCAT('%', :address, '%'))
                  AND NOT EXISTS (
                      SELECT b FROM Booking b JOIN b.cars bookedCar
                      WHERE bookedCar.id = c.id
                        AND (
                            (:pickupDateTime BETWEEN b.startDateTime AND b.endDateTime)
                            OR (:returnDateTime BETWEEN b.startDateTime AND b.endDateTime)
                            OR (b.startDateTime BETWEEN :pickupDateTime AND :returnDateTime)
                        )
                  )
            """)
    List<Car> searchAvailableCars(@Param("address") String address,
                                  @Param("pickupDateTime") LocalDateTime pickupDateTime,
                                  @Param("returnDateTime") LocalDateTime returnDateTime);

    List<Car> findByOwner_Email(String email);

    Car findById(long id);

    @Query("SELECT c.owner FROM Car c WHERE c.id = :carId")
    Owner findOwnerByCarId(@Param("carId") Long carId);
}
