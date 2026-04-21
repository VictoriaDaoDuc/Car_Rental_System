package com.example.carrental.model;

import com.example.carrental.dto.PersonInfo;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String bookingNo;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private String paymentMethod;
    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToMany
    @JoinTable(name = "booking_car",
            joinColumns = @JoinColumn(name = "booking_id"),
            inverseJoinColumns = @JoinColumn(name = "car_id"))
    private List<Car> cars;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL)
    private Feedback feedback;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "fullName", column = @Column(name = "renter_full_name")),
            @AttributeOverride(name = "birthDate", column = @Column(name = "renter_birth_date")),
            @AttributeOverride(name = "phone", column = @Column(name = "renter_phone")),
            @AttributeOverride(name = "email", column = @Column(name = "renter_email")),
            @AttributeOverride(name = "nationalId", column = @Column(name = "renter_national_id")),
            @AttributeOverride(name = "drivingLicense", column = @Column(name = "renter_driving_license")),
            @AttributeOverride(name = "address", column = @Column(name = "renter_address"))
    })
    private PersonInfo renterInfo;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "fullName", column = @Column(name = "driver_full_name")),
            @AttributeOverride(name = "birthDate", column = @Column(name = "driver_birth_date")),
            @AttributeOverride(name = "phone", column = @Column(name = "driver_phone")),
            @AttributeOverride(name = "email", column = @Column(name = "driver_email")),
            @AttributeOverride(name = "nationalId", column = @Column(name = "driver_national_id")),
            @AttributeOverride(name = "drivingLicense", column = @Column(name = "driver_driving_license")),
            @AttributeOverride(name = "address", column = @Column(name = "driver_address"))
    })
    private PersonInfo driverInfo;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    @Override
    public String toString() {
        return "Booking{" +
                "bookingNo='" + bookingNo + '\'' +
                ", customer=" + (customer != null ? customer.getEmail() : "null") +
                ", car=" + (cars != null && !cars.isEmpty() ? cars.get(0).getId() : "none") +
                ", start=" + startDateTime +
                ", end=" + endDateTime +
                ", status='" + status + '\'' +
                '}';
    }


}

