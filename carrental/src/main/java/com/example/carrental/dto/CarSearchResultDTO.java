package com.example.carrental.dto;

import lombok.Data;

@Data
public class CarSearchResultDTO {
    private Long id;
    private String brand;
    private String model;
    private String address;
    private String status;
    private String image;

    // Default value
    private double rating;
    private int completedBookings = 0;

}

