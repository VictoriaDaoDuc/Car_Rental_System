package com.example.carrental.repository;

import com.example.carrental.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserIdAndUserRole(Long userId, String userRole);

    List<Transaction> findByUserIdAndUserRoleAndCreatedAtBetween(
            Long userId,
            String userRole,
            LocalDateTime startDate,
            LocalDateTime endDate
    );
}
