package com.banking.banking_application;

import java.util.Locale;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/account")
public class AccountController {

    private static final Logger logger =
            LoggerFactory.getLogger(AccountController.class);

    private final AccountService accountService;
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final ExcelStatementService excelStatementService;
    private final PdfStatementService pdfStatementService;
    private final MessageSource messageSource;
    private final TranslationService translationService;

    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public AccountController(
            AccountService accountService,
            UserService userService,
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            ExcelStatementService excelStatementService,
            PdfStatementService pdfStatementService,
            MessageSource messageSource,
            TranslationService translationService) {

        this.accountService = accountService;
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.excelStatementService = excelStatementService;
        this.pdfStatementService = pdfStatementService;
        this.messageSource = messageSource;
        this.translationService = translationService;
    }

    @GetMapping("/translations")
    public Map<String, String> getTranslations(
            @RequestParam(name = "lang", defaultValue = "en") String lang) {

        Locale locale = Locale.forLanguageTag(lang);
        return translationService.getTranslations(locale);
    }
    
    @PostMapping("/register")
    public String register(
            @RequestBody RegistrationRequest request,
            Locale locale) {

        logger.info("Registration attempt for email: {}",
                request.getEmail());

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());

        Account account = new Account();
        account.setName(request.getName());
        account.setPhone(request.getPhone());
        account.setAddress(request.getAddress());

        boolean success = userService.register(user, account);

        if (!success) {
            logger.warn(
                    "Registration failed. Email already exists: {}",
                    request.getEmail()
            );

            return messageSource.getMessage(
                    "email.exists",
                    null,
                    locale
            );
        }

        logger.info(
                "Account created successfully for email: {}",
                request.getEmail()
        );

        return messageSource.getMessage(
                "account.created",
                null,
                locale
        );
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse,
            HttpSession session,
            Locale locale) {

        logger.info("Login attempt for email: {}", request.getEmail());

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    request.getEmail(),
                                    request.getPassword()
                            )
                    );

            SecurityContext securityContext =
                    SecurityContextHolder.createEmptyContext();

            securityContext.setAuthentication(authentication);
            SecurityContextHolder.setContext(securityContext);

            securityContextRepository.saveContext(
                    securityContext,
                    httpRequest,
                    httpResponse
            );

            User user = userRepository
                    .findByEmail(request.getEmail())
                    .orElseThrow();

            int userId = user.getId();

            long accountNumber =
                    accountService.getAccountNumber(userId);

            session.setAttribute("userId", userId);
            session.setAttribute("accountNumber", accountNumber);

            logger.info(
                    "Login successful for email: {}, account number: {}",
                    request.getEmail(),
                    accountNumber
            );

            return ResponseEntity.ok(
                    messageSource.getMessage(
                            "login.success",
                            null,
                            locale
                    ) + ":" + accountNumber
            );

        } catch (AuthenticationException e) {

            logger.warn(
                    "Login failed for email: {}",
                    request.getEmail()
            );

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(
                            messageSource.getMessage(
                                    "login.failed",
                                    null,
                                    locale
                            )
                    );
        }
    }
    @PostMapping("/deposit")
    public String deposit(
            @RequestBody DepositRequest request,
            HttpSession session,
            Locale locale) {

        Integer userId =
                (Integer) session.getAttribute("userId");

        logger.info(
                "Deposit request for userId: {}, amount: {}",
                userId,
                request.getAmount()
        );

        accountService.deposit(
                userId,
                request.getAmount()
        );

        logger.info(
                "Deposit successful for userId: {}, amount: {}",
                userId,
                request.getAmount()
        );

        return messageSource.getMessage(
                "deposit.success",
                null,
                locale
        );
    }

    @GetMapping("/balance")
    public Object getBalance(HttpSession session) {

        Integer userId =
                (Integer) session.getAttribute("userId");

        logger.info(
                "Balance requested for userId: {}",
                userId
        );

        return accountService.getBalance(userId);
    }

    @PostMapping("/withdraw")
    public String withdraw(
            @RequestBody WithdrawRequest request,
            HttpSession session,
            Locale locale) {

        Integer userId =
                (Integer) session.getAttribute("userId");

        logger.info(
                "Withdrawal request for userId: {}, amount: {}",
                userId,
                request.getAmount()
        );

        boolean success =
                accountService.withdraw(
                        userId,
                        request.getAmount()
                );

        if (success) {
            logger.info(
                    "Withdrawal successful for userId: {}, amount: {}",
                    userId,
                    request.getAmount()
            );

            return messageSource.getMessage(
                    "withdraw.success",
                    null,
                    locale
            );
        }

        logger.warn(
                "Withdrawal failed due to insufficient balance. userId: {}, amount: {}",
                userId,
                request.getAmount()
        );

        return messageSource.getMessage(
                "withdraw.insufficient",
                null,
                locale
        );
    }

    @GetMapping("/transactions")
    public Object getTransactionHistory(HttpSession session) {

        Integer userId =
                (Integer) session.getAttribute("userId");

        logger.info(
                "Transaction history requested for userId: {}",
                userId
        );

        return accountService.getTransactionHistory(userId);
    }

    @GetMapping("/statement/excel")
    public ResponseEntity<byte[]> downloadExcel(
            HttpSession session,
            @RequestParam(name = "lang", defaultValue = "en") String lang)
            throws Exception {

        Integer userId =
                (Integer) session.getAttribute("userId");

        logger.info(
                "Excel statement requested for userId: {}, language: {}",
                userId,
                lang
        );

        long accountNumber =
                accountService.getAccountNumber(userId);

        logger.info(
                "Excel statement requested for accountNumber: {}",
                accountNumber
        );

        byte[] excelFile =
                excelStatementService.generateExcel(userId, lang);

        logger.info(
                "Excel statement generated successfully for userId: {}",
                userId
        );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=account-" +
                                accountNumber + "-statement.xlsx"
                )
                .contentType(
                        MediaType.parseMediaType(
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                        )
                )
                .body(excelFile);
    }

    @GetMapping("/statement/pdf")
    public ResponseEntity<byte[]> downloadPdf(
            HttpSession session,
            @RequestParam(name = "lang", defaultValue = "en") String lang)
            throws Exception {

        Integer userId =
                (Integer) session.getAttribute("userId");

        logger.info(
                "PDF statement requested for userId: {}",
                userId
        );

        long accountNumber =
                accountService.getAccountNumber(userId);

        logger.info(
                "PDF statement requested for accountNumber: {}",
                accountNumber
        );

        byte[] pdfFile =
                pdfStatementService.generatePdf(userId, lang);

        logger.info(
                "PDF statement generated successfully for userId: {}",
                userId
        );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=account-" +
                                accountNumber + "-statement.pdf"
                )
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfFile);
    }

    @PostMapping("/logout")
    public String logout(
            HttpSession session,
            Locale locale) {

        logger.info("Logout request received");

        SecurityContextHolder.clearContext();
        session.invalidate();

        logger.info("Logout successful");

        return messageSource.getMessage(
                "logout.success",
                null,
                locale
        );
    }
}