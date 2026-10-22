package com.banking.banking_application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionHistoryRepository transactionHistoryRepository;

    @InjectMocks
    private AccountService accountService;

    private Account account;

    private final int userId = 1;

    @BeforeEach
    void setUp() {
        account = new Account();
        account.setBalance(1000.00);
        account.setAccountNumber(100001L);
    }

    @Test
    void testGetBalance() {
        when(accountRepository.findByUserId(userId))
                .thenReturn(Optional.of(account));

        double balance = accountService.getBalance(userId);

        assertEquals(1000.00, balance, 0.001);

        verify(accountRepository).findByUserId(userId);
    }

    @Test
    void testDeposit() {
        when(accountRepository.findByUserId(userId))
                .thenReturn(Optional.of(account));

        accountService.deposit(userId, 500.00);

        assertEquals(1500.00, account.getBalance(), 0.001);

        verify(accountRepository).save(account);
        verify(transactionHistoryRepository).save(
                argThat(transaction ->
                        transaction.getUserId() == userId
                        && "DEPOSIT".equals(transaction.getType())
                        && transaction.getAmount() == 500.00
                        && transaction.getBalance() == 1500.00)
        );
    }

    @Test
    void testWithdrawSuccessfully() {
        when(accountRepository.findByUserId(userId))
                .thenReturn(Optional.of(account));

        boolean result = accountService.withdraw(userId, 300.00);

        assertTrue(result);
        assertEquals(700.00, account.getBalance(), 0.001);

        verify(accountRepository).save(account);
        verify(transactionHistoryRepository).save(
                argThat(transaction ->
                        transaction.getUserId() == userId
                        && "WITHDRAW".equals(transaction.getType())
                        && transaction.getAmount() == 300.00
                        && transaction.getBalance() == 700.00)
        );
    }

    @Test
    void testWithdrawWithInsufficientBalance() {
        when(accountRepository.findByUserId(userId))
                .thenReturn(Optional.of(account));

        boolean result = accountService.withdraw(userId, 1500.00);

        assertFalse(result);
        assertEquals(1000.00, account.getBalance(), 0.001);

        verify(accountRepository, never()).save(any(Account.class));
        verify(transactionHistoryRepository, never())
                .save(any(TransactionHistory.class));
    }

    @Test
    void testGetAccountNumber() {
        when(accountRepository.findByUserId(userId))
                .thenReturn(Optional.of(account));

        long accountNumber = accountService.getAccountNumber(userId);

        assertEquals(100001L, accountNumber);
    }
}