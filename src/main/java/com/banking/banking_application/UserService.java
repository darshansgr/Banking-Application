package com.banking.banking_application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private static final Logger logger =
            LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    private final AccountRepository accountRepository;

    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       AccountRepository accountRepository,
                       PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;

        this.accountRepository = accountRepository;

        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public boolean register(User user, Account account) {

        logger.info("Registration started for email: {}",
                user.getEmail());

        if (userRepository.existsByEmail(user.getEmail())) {

            logger.warn("Registration failed. Email already exists: {}",
                    user.getEmail());

            return false;
        }

        String hashedPassword =
                passwordEncoder.encode(user.getPassword());

        user.setPassword(hashedPassword);

        User savedUser = userRepository.save(user);

        account.setUser(savedUser);

        accountRepository.save(account);

        logger.info("Registration successful for email: {}",
                user.getEmail());

        return true;
    }

}