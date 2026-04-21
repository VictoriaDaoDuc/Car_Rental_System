package com.example.carrental.model;

public enum BookingStatus {
    PENDING_DEPOSIT("Pending deposit"),
    CONFIRMED("Confirmed"),
    IN_PROGRESS("In-progress"),
    PENDING_PAYMENT("Pending Payment"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String label;

    BookingStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}


