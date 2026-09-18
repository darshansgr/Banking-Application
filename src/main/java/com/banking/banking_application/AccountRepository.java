package com.banking.banking_application;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByUserId(int userId);

    Optional<Account> findByAccountNumber(long accountNumber);
}