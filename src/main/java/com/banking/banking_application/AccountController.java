package com.banking.banking_application;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/register")
    public String register(@RequestBody RegistrationRequest request) {

        User user = new User();

        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());

        Account account = new Account();

        account.setName(request.getName());
        account.setPhone(request.getPhone());
        account.setAddress(request.getAddress());

        boolean success = accountService.register(user, account);

        if (!success) {
            return "Email already exists. Please use another email.";
        }

        return "Account created successfully";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request,
                        HttpSession session) {

        int userId = accountService.login(request);

        if (userId == -1) {
            return "Invalid email or password";
        }

        long accountNumber =
                accountService.getAccountNumber(userId);

        session.setAttribute("userId", userId);
        session.setAttribute("accountNumber", accountNumber);

        return "Login successful:" + accountNumber;
    }

    @PostMapping("/deposit")
    public String deposit(@RequestBody DepositRequest request,
                          HttpSession session) {

        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return "Please login first";
        }

        accountService.deposit(
                userId,
                request.getAmount()
        );

        return "Money deposited successfully";
    }

    @GetMapping("/balance")
    public Object getBalance(HttpSession session) {

        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return "Please login first";
        }

        return accountService.getBalance(userId);
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestBody WithdrawRequest request,
                           HttpSession session) {

        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return "Please login first";
        }

        boolean success = accountService.withdraw(
                userId,
                request.getAmount()
        );

        if (success) {
            return "Money withdrawn successfully";
        }

        return "Insufficient balance";
    }

    @GetMapping("/transactions")
    public Object getTransactionHistory(HttpSession session) {

        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return "Please login first";
        }

        return accountService.getTransactionHistory(userId);
    }
    
    @PostMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "Logout successful";
    }
}