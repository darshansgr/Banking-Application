package com.banking.banking_application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionHistoryRepository transactionHistoryRepository;

    public AccountService(AccountRepository accountRepository,
                          TransactionHistoryRepository transactionHistoryRepository) {
        this.accountRepository = accountRepository;
        this.transactionHistoryRepository = transactionHistoryRepository;
    }

    public long getAccountNumber(int userId) {

        Account account = accountRepository
                .findByUserId(userId)
                .orElseThrow();

        return account.getAccountNumber();
    }

    @Transactional
    public void deposit(int userId, double amount) {

        Account account = accountRepository
                .findByUserId(userId)
                .orElseThrow();

        double newBalance = account.getBalance() + amount;

        account.setBalance(newBalance);

        accountRepository.save(account);

        TransactionHistory transaction = new TransactionHistory();

        transaction.setUserId(userId);
        transaction.setType("DEPOSIT");
        transaction.setAmount(amount);
        transaction.setBalance(newBalance);

        transactionHistoryRepository.save(transaction);
    }

    public double getBalance(int userId) {

        Account account = accountRepository
                .findByUserId(userId)
                .orElseThrow();

        return account.getBalance();
    }

    @Transactional
    public boolean withdraw(int userId, double amount) {

        Account account = accountRepository
                .findByUserId(userId)
                .orElseThrow();

        if (account.getBalance() < amount) {
            return false;
        }

        double newBalance = account.getBalance() - amount;

        account.setBalance(newBalance);

        accountRepository.save(account);

        TransactionHistory transaction = new TransactionHistory();

        transaction.setUserId(userId);
        transaction.setType("WITHDRAW");
        transaction.setAmount(amount);
        transaction.setBalance(newBalance);

        transactionHistoryRepository.save(transaction);

        return true;
    }

    public java.util.List<TransactionHistory> getTransactionHistory(
            int userId) {

        return transactionHistoryRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
    }
}