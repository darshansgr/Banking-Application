package com.banking.banking_application;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger =
            LoggerFactory.getLogger(LoggingAspect.class);

    private final AccountRepository accountRepository;

    public LoggingAspect(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Around("execution(* com.banking.banking_application..*Service.*(..))")
    public Object logServiceMethod(ProceedingJoinPoint joinPoint)
            throws Throwable {

        String className =
                joinPoint.getTarget().getClass().getSimpleName();

        String methodName =
                joinPoint.getSignature().getName();

        Object[] arguments =
                joinPoint.getArgs();

        String accountNumber = getAccountNumber(arguments);

        logger.info(
                "Entering {}.{}() | accountNumber={} | input={}",
                className,
                methodName,
                accountNumber,
                arguments
        );

        try {

            Object result = joinPoint.proceed();

            logger.info(
                    "Exiting {}.{}() | accountNumber={} | output={}",
                    className,
                    methodName,
                    accountNumber,
                    result
            );

            return result;

        } catch (Exception e) {

            logger.error(
                    "Exception in {}.{}() | accountNumber={} | error={}",
                    className,
                    methodName,
                    accountNumber,
                    e.getMessage()
            );

            throw e;
        }
    }

    private String getAccountNumber(Object[] arguments) {

        for (Object argument : arguments) {

            if (argument instanceof Integer userId) {

                return accountRepository
                        .findByUserId(userId)
                        .map(account ->
                                String.valueOf(account.getAccountNumber()))
                        .orElse("N/A");
            }
        }

        return "N/A";
    }
}