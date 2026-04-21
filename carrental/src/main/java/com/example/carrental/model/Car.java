package com.example.carrental.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Car {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String licensePlate;
    private String name;
    private String brand;
    private String model;
    private String color;
    private int numberOfSeats;
    private int productionYear;
    private String transmissionType;
    private String fuelType;
    private Double mileage;
    private Double fuelConsumption;
    private Double basePrice;
    private Double reposit;
    private String address;
    private String description;
    private String additionalFunctions;
    private String termsOfUse;
    private String images;
    @Enumerated(EnumType.STRING)
    private CarStatus status;
    @ManyToOne
    @JoinColumn(name = "owner_id")
    private Owner owner;
    @ManyToMany(mappedBy = "cars",cascade = CascadeType.ALL)
    private List<Booking> bookingList;
}
