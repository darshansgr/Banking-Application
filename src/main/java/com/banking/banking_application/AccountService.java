package com.banking.banking_application;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionHistoryRepository transactionHistoryRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(UserRepository userRepository,
                          AccountRepository accountRepository,
                          TransactionHistoryRepository transactionHistoryRepository,
                          PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transactionHistoryRepository = transactionHistoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public boolean register(User user, Account account) {

        if (userRepository.existsByEmail(user.getEmail())) {
            return false;
        }

        String hashedPassword =
                passwordEncoder.encode(user.getPassword());

        user.setPassword(hashedPassword);

        User savedUser = userRepository.save(user);

        account.setUser(savedUser);

        accountRepository.save(account);

        return true;
    }

    public int login(LoginRequest loginRequest) {

        User user = userRepository
                .findByEmail(loginRequest.getEmail())
                .orElse(null);

        if (user == null) {
            return -1;
        }

        boolean passwordMatches = passwordEncoder.matches(
                loginRequest.getPassword(),
                user.getPassword()
        );

        if (!passwordMatches) {
            return -1;
        }

        return user.getId();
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