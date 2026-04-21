package com.example.carrental.service;

import com.example.carrental.model.*;
import com.example.carrental.repository.CarRepository;
import com.example.carrental.repository.CustomerRepository;
import com.example.carrental.repository.OwnerRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final CustomerRepository customerRepository;
    private final OwnerRepository ownerRepository;
    private final TransactionService transactionService;
    private final CarRepository carRepository;
    public double getBalanceCustomer(Customer customer) {
        return customer.getWallet();
    }

    public double getBalanceOwner(Owner owner) {
        return owner.getWallet();
    }

    public Double getWalletBalance(Long userId, String userRole) {
        if ("CUSTOMER".equals(userRole)) {
            return customerRepository.findById(userId)
                    .map(Customer::getWallet)
                    .orElse(0.0);
        } else if ("OWNER".equals(userRole)) {
            return ownerRepository.findById(userId)
                    .map(Owner::getWallet)
                    .orElse(0.0);
        }
        return 0.0;
    }
    public void topUpWallet(Long userId, String userRole, Double amount) {
        if ("CUSTOMER".equals(userRole)) {
            Customer customer = customerRepository.findById(userId)
                    .orElseThrow(() -> new EntityNotFoundException("Customer do not exist."));
            topUpCustomer(customer,amount);
        } else if ("OWNER".equals(userRole)) {
            Owner owner = ownerRepository.findById(userId)
                    .orElseThrow(() -> new EntityNotFoundException("Owner do not exist."));
            topUpOwner(owner,amount);
        }
    }
    public void withdrawWallet(Long userId, String userRole, Double amount) {
        if ("CUSTOMER".equals(userRole)) {
            Customer customer = customerRepository.findById(userId)
                    .orElseThrow(() -> new EntityNotFoundException("Customer do not exist."));
            withdrawCustomer(customer,amount);
        } else if ("OWNER".equals(userRole)) {
            Owner owner = ownerRepository.findById(userId)
                    .orElseThrow(() -> new EntityNotFoundException("Owner do not exist."));
            withdrawOwner(owner,amount);
        }
    }

    public void withdrawOwner(Owner owner, double amount) {
        if (owner.getWallet() < amount) return;
        owner.setWallet(owner.getWallet() - amount);
        ownerRepository.save(owner);
        transactionService.addTransaction(owner.getId(), "OWNER", -amount, TransactionType.WITHDRAW, "N/A", "N/A");
    }

    public void withdrawCustomer(Customer customer, double amount) {
        if (customer.getWallet() < amount) return;
        customer.setWallet(customer.getWallet() - amount);
        customerRepository.save(customer);
        transactionService.addTransaction(customer.getId(), "CUSTOMER", -amount, TransactionType.WITHDRAW, "N/A", "N/A");
    }

    public void topUpCustomer(Customer customer, double amount) {
        double current = customer.getWallet();
        customer.setWallet(current + amount);
        customerRepository.save(customer);
        transactionService.addTransaction(customer.getId(), "CUSTOMER", amount, TransactionType.TOP_UP, "N/A", "N/A");
    }

    public void topUpOwner(Owner owner, double amount) {
        double current = owner.getWallet();
        owner.setWallet(current + amount);
        ownerRepository.save(owner);
        transactionService.addTransaction(owner.getId(), "OWNER", amount, TransactionType.TOP_UP, "N/A", "N/A");
    }
    public boolean payDeposit(Customer customer, double amount, Long carId, String bookingNo) {
        if (customer.getWallet() < amount) return false;
        customer.setWallet(customer.getWallet() - amount);
        //Find car name
        String carName = carRepository.findById(carId)
                .map(Car::getName)
                .orElse(null);
        transactionService.addTransaction(customer.getId(), "CUSTOMER", -amount, TransactionType.PAY_DEPOSIT, bookingNo, carName);
        customerRepository.save(customer);
        return true;
    }
    public void receiveDeposit(Owner owner, double amount,Long carId, String bookingNo) {
        double current = owner.getWallet();
        owner.setWallet(current + amount);
        ownerRepository.save(owner);
        //Find car name
        String carName = carRepository.findById(carId)
                .map(Car::getName)
                .orElse(null);
        transactionService.addTransaction(owner.getId(), "OWNER", amount, TransactionType.RECEIVE_DEPOSIT, bookingNo, carName);
    }

    public void refundDeposit(Customer customer, double amount, Booking booking) {
        double current = customer.getWallet();
        customer.setWallet(current + amount);
        customerRepository.save(customer);
        transactionService.addTransaction(customer.getId(), "CUSTOMER", amount, TransactionType.REFUND_DEPOSIT, booking.getBookingNo(), booking.getCars().get(0).getName());
    }

    public boolean offsetFinalPayment(Customer customer, Booking booking, double totalAmount, double deposit) {
        double current = customer.getWallet();
        if (totalAmount > deposit) {
            double remaining = totalAmount - deposit;
            if (customer.getWallet() < remaining) {
                return false;
            } else {
                customer.setWallet(current - remaining);
                customerRepository.save(customer);
                transactionService.addTransaction(customer.getId(), "CUSTOMER", -remaining, TransactionType.OFFSET_FINAL_PAYMENT, booking.getBookingNo(), booking.getCars().get(0).getName());
                return true;
            }
        } else if (totalAmount < deposit) {
            double refund = deposit - totalAmount;
            customer.setWallet(current + refund);
            customerRepository.save(customer);
            transactionService.addTransaction(customer.getId(), "CUSTOMER", refund, TransactionType.OFFSET_FINAL_PAYMENT, booking.getBookingNo(), booking.getCars().get(0).getName());
            return true;
        } else {
            transactionService.addTransaction(customer.getId(), "CUSTOMER", 0.0, TransactionType.OFFSET_FINAL_PAYMENT, booking.getBookingNo(), booking.getCars().get(0).getName());
            return true;
        }
    }
}
