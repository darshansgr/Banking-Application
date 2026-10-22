package com.banking.banking_application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class AccountServiceIntegrationTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    
    private final int userId = 11;

    @BeforeEach
    void setUp() {
        // Verify that the test account exists.
        assertTrue(
                accountRepository.findByUserId(userId).isPresent(),
                "Test account must exist in the database"
        );
    }

    @Test
    void testGetBalance() {

        double expectedBalance = accountRepository
                .findByUserId(userId)
                .orElseThrow()
                .getBalance();

        double actualBalance = accountService.getBalance(userId);

        assertEquals(expectedBalance, actualBalance, 0.001);
    }

    @Test
    void testDeposit() {

        double initialBalance = accountService.getBalance(userId);
        double depositAmount = 500.00;

        accountService.deposit(userId, depositAmount);

        double updatedBalance = accountService.getBalance(userId);

        assertEquals(
                initialBalance + depositAmount,
                updatedBalance,
                0.001
        );
    }

    @Test
    void testWithdrawSuccessfully() {

        double initialBalance = accountService.getBalance(userId);
        double withdrawAmount = 100.00;

        assertTrue(initialBalance >= withdrawAmount,
                "Test account must have sufficient balance");

        boolean result = accountService.withdraw(userId, withdrawAmount);

        assertTrue(result);

        double updatedBalance = accountService.getBalance(userId);

        assertEquals(
                initialBalance - withdrawAmount,
                updatedBalance,
                0.001
        );
    }

    @Test
    void testWithdrawWithInsufficientBalance() {

        double initialBalance = accountService.getBalance(userId);

        double withdrawAmount = initialBalance + 10000.00;

        boolean result = accountService.withdraw(userId, withdrawAmount);

        assertFalse(result);

        double updatedBalance = accountService.getBalance(userId);

        assertEquals(initialBalance, updatedBalance, 0.001);
    }

    @Test
    void testGetAccountNumber() {

        long expectedAccountNumber = accountRepository
                .findByUserId(userId)
                .orElseThrow()
                .getAccountNumber();

        long actualAccountNumber = accountService.getAccountNumber(userId);

        assertEquals(expectedAccountNumber, actualAccountNumber);
    }
}