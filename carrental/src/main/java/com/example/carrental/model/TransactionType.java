package com.example.carrental.model;

import lombok.Getter;

@Getter
public enum TransactionType {
    WITHDRAW("Withdraw"),
    TOP_UP("Top-up"),
    PAY_DEPOSIT("Pay deposit"),
    RECEIVE_DEPOSIT("Receive deposit"),
    REFUND_DEPOSIT("Refund deposit"),
    OFFSET_FINAL_PAYMENT("Offset final payment");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

}
