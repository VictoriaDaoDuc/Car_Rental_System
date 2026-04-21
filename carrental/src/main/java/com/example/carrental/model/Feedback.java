package com.example.carrental.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int ratings; //1-5 stars

    @Column(columnDefinition = "TEXT")
    private String content;

    private LocalDateTime dateTime;

    @OneToOne
    @JoinColumn(name = "booking_id", unique = true)
    private Booking booking;
}
