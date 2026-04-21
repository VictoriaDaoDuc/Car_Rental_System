package com.example.carrental.service;

import com.example.carrental.model.Transaction;
import com.example.carrental.model.TransactionType;
import com.example.carrental.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public void addTransaction(Long userId,
                               String userRole,
                               Double amount,
                               TransactionType transactionType,
                               String bookingNo,
                               String carName) {
        Transaction transaction = new Transaction();
        transaction.setUserId(userId);
        transaction.setUserRole("ROLE_"+userRole);
        transaction.setTransactionType(transactionType);
        transaction.setAmount(amount);
        transaction.setBookingNo(bookingNo);
        transaction.setCarName(carName);
        transaction.setCreatedAt(LocalDateTime.now());
        System.out.println(transaction);
        transactionRepository.save(transaction);
    }

    public List<Transaction> getTransactionsByUser(Long userId, String userRole) {
        userRole="ROLE_"+userRole;
        return transactionRepository.findByUserIdAndUserRole(userId, userRole);
    }

    public List<Transaction> getTransactionHistory(Long userId, String userRole, LocalDateTime startDate, LocalDateTime endDate) {
        userRole="ROLE_"+userRole;
        if (startDate == null) {
            startDate = LocalDateTime.now().minusDays(90).withHour(0).withMinute(0).withSecond(0).withNano(0);
        }
        if (endDate == null) {
            endDate = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59).withNano(999999999);
        }

        return transactionRepository.findByUserIdAndUserRoleAndCreatedAtBetween(userId,userRole, startDate, endDate);
    }

}

