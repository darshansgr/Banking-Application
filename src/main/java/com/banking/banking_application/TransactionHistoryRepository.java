package com.banking.banking_application;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionHistoryRepository
        extends JpaRepository<TransactionHistory, Long> {

    List<TransactionHistory> findByUserIdOrderByCreatedAtDesc(int userId);
}