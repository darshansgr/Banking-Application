package com.banking.banking_application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.bonigarcia.wdm.WebDriverManager;

class AccountUITest {

    private WebDriver driver;
    private WebDriverWait wait;

    private static final String BASE_URL = "http://localhost:8081";
    private static final String TEST_EMAIL = "test1@gmail.com";
    private static final String TEST_PASSWORD = "123123";

    @BeforeEach
    void setUp() {

        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-save-password-bubble");
        options.addArguments("--incognito");

        driver = new ChromeDriver(options);

        driver.manage().window().setSize(new Dimension(1280, 900));

        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get(BASE_URL);
    }

    @AfterEach
    void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }

    // TEST 1: Login, Deposit, Withdraw, Transaction History

    @Test
    void testDepositWithdrawAndTransactionHistory() {

        // Login
        loginWithTestAccount();

        // Check initial balance
        driver.findElement(By.id("checkBalanceButton")).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("balanceSection")));

        double initialBalance = getBalance();

        // Deposit ₹500
        driver.findElement(By.id("depositMoneyButton")).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("depositSection")));

        WebElement depositInput =
                driver.findElement(By.id("depositAmount"));

        depositInput.clear();
        depositInput.sendKeys("500");

        driver.findElement(
                By.cssSelector("#depositForm button[type='submit']"))
                .click();

        closeMessageModalIfVisible();

        // Verify balance after deposit
        driver.findElement(By.id("checkBalanceButton")).click();

        wait.until(
                d -> Math.abs(
                        getBalance() - (initialBalance + 500.00)) < 0.01);

        assertEquals(
                initialBalance + 500.00,
                getBalance(),
                0.01,
                "Balance should increase by ₹500 after deposit");

        // Withdraw ₹200
        driver.findElement(By.id("withdrawMoneyButton")).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("withdrawSection")));

        WebElement withdrawInput =
                driver.findElement(By.id("withdrawAmount"));

        withdrawInput.clear();
        withdrawInput.sendKeys("200");

        driver.findElement(
                By.cssSelector("#withdrawForm button[type='submit']"))
                .click();

        closeMessageModalIfVisible();

        // Verify final balance
        driver.findElement(By.id("checkBalanceButton")).click();

        wait.until(
                d -> Math.abs(
                        getBalance() - (initialBalance + 300.00)) < 0.01);

        assertEquals(
                initialBalance + 300.00,
                getBalance(),
                0.01,
                "Balance should decrease by ₹200 after withdrawal");

        assertTrue(
                getBalance() >= 0,
                "Balance should not be negative");

        // Open transaction history
        driver.findElement(By.id("transactionButton")).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("transactionSection")));

        // Wait for at least two transaction rows
        wait.until(
                d -> driver.findElements(
                        By.cssSelector("#transactionBody tr")).size() >= 2);

        List<WebElement> rows = driver.findElements(
                By.cssSelector("#transactionBody tr"));

        boolean depositFound = false;
        boolean withdrawalFound = false;

        for (WebElement row : rows) {

            String rowText = row.getText().toUpperCase();

            if (rowText.contains("DEPOSIT")) {
                depositFound = true;
            }

            if (rowText.contains("WITHDRAW")) {
                withdrawalFound = true;
            }
        }

        assertTrue(
                depositFound,
                "Deposit transaction should appear in history");

        assertTrue(
                withdrawalFound,
                "Withdrawal transaction should appear in history");

        // Logout
        WebElement logoutButton = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.id("logoutButton")));

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'center'});",
                logoutButton);

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("logoutButton")));

        // Click the logout button
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();",
                driver.findElement(By.id("logoutButton")));

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("loginSection")));

        assertTrue(
                driver.findElement(By.id("loginSection")).isDisplayed(),
                "Login section should be visible after logout");
    }

    // TEST 2: Invalid Login

    @Test
    void testInvalidLogin() {

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("loginEmail")))
                .sendKeys("invaliduser@example.com");

        driver.findElement(By.id("loginPassword"))
                .sendKeys("WrongPassword123");

        driver.findElement(
                By.cssSelector("#loginForm button[type='submit']"))
                .click();

        // Wait for error modal
        WebElement modal = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("messageModal")));

        WebElement messageElement = modal.findElement(
                By.id("modalMessage"));

        wait.until(
                d -> !messageElement.getText().trim().isEmpty());

        String message = messageElement.getText();

        assertTrue(
                !message.isBlank(),
                "An error message should appear for invalid login");

        assertTrue(
                driver.findElement(By.id("loginSection")).isDisplayed(),
                "Login section should remain visible");

        closeMessageModalIfVisible();
    }

    // TEST 3: Deposit Zero

    @Test
    void testDepositZero() {

        loginWithTestAccount();

        // Record balance before the operation
        driver.findElement(By.id("checkBalanceButton")).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("balanceSection")));

        double balanceBefore = getBalance();

        // Open deposit section
        driver.findElement(By.id("depositMoneyButton")).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("depositSection")));

        WebElement amount =
                driver.findElement(By.id("depositAmount"));

        amount.clear();
        amount.sendKeys("0");

        // Submit zero deposit
        driver.findElement(
                By.cssSelector("#depositForm button[type='submit']"))
                .click();

        // Wait for the modal
        WebElement modal = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("messageModal")));

        WebElement messageElement = modal.findElement(
                By.id("modalMessage"));

        // Wait until Vue renders the message text
        wait.until(
                d -> !messageElement.getText().trim().isEmpty());

        String message = messageElement.getText();

        assertTrue(
                !message.isBlank(),
                "An error message should appear for a zero deposit");

        closeMessageModalIfVisible();

        // Verify the balance has not changed
        driver.findElement(By.id("checkBalanceButton")).click();

        wait.until(
                d -> Math.abs(getBalance() - balanceBefore) < 0.01);

        assertEquals(
                balanceBefore,
                getBalance(),
                0.01,
                "Balance should not change after a zero deposit");
    }

    // TEST 4: Deposit Negative Amount

    @Test
    void testDepositNegativeAmount() {

        loginWithTestAccount();

        // Record balance before the operation
        driver.findElement(By.id("checkBalanceButton")).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("balanceSection")));

        double balanceBefore = getBalance();

        // Open deposit section
        driver.findElement(By.id("depositMoneyButton")).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("depositSection")));

        WebElement amount =
                driver.findElement(By.id("depositAmount"));

        amount.clear();
        amount.sendKeys("-100");

        // Submit negative deposit
        driver.findElement(
                By.cssSelector("#depositForm button[type='submit']"))
                .click();

        // Wait for the modal
        WebElement modal = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("messageModal")));

        WebElement messageElement = modal.findElement(
                By.id("modalMessage"));

        // Wait until Vue renders the message text
        wait.until(
                d -> !messageElement.getText().trim().isEmpty());

        String message = messageElement.getText();

        assertTrue(
                !message.isBlank(),
                "An error message should appear for a negative deposit");

        closeMessageModalIfVisible();

        // Verify the balance has not changed
        driver.findElement(By.id("checkBalanceButton")).click();

        wait.until(
                d -> Math.abs(getBalance() - balanceBefore) < 0.01);

        assertEquals(
                balanceBefore,
                getBalance(),
                0.01,
                "Balance should not change after a negative deposit");
    }

    // TEST 5: Withdraw More Than Available Balance

    @Test
    void testWithdrawMoreThanAvailableBalance() {

        loginWithTestAccount();

        // Get current balance
        driver.findElement(By.id("checkBalanceButton")).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("balanceSection")));

        double balanceBefore = getBalance();

        // Attempt to withdraw more than the available balance
        double withdrawalAmount = balanceBefore + 1000.00;

        driver.findElement(By.id("withdrawMoneyButton")).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("withdrawSection")));

        WebElement amount =
                driver.findElement(By.id("withdrawAmount"));

        amount.clear();
        amount.sendKeys(String.valueOf(withdrawalAmount));

        driver.findElement(
                By.cssSelector("#withdrawForm button[type='submit']"))
                .click();

        // Wait for the insufficient-balance message
        WebElement modal = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("messageModal")));

        WebElement messageElement = modal.findElement(
                By.id("modalMessage"));

        wait.until(
                d -> !messageElement.getText().trim().isEmpty());

        String message = messageElement.getText();

        assertTrue(
                message.toLowerCase().contains("insufficient"),
                "Expected an insufficient-balance message, but got: "
                        + message);

        closeMessageModalIfVisible();

        // Verify the balance has not changed
        driver.findElement(By.id("checkBalanceButton")).click();

        wait.until(
                d -> Math.abs(getBalance() - balanceBefore) < 0.01);

        assertEquals(
                balanceBefore,
                getBalance(),
                0.01,
                "Balance should not change after a rejected withdrawal");
    }

    // HELPER: Login

    private void loginWithTestAccount() {

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("loginEmail")))
                .sendKeys(TEST_EMAIL);

        driver.findElement(By.id("loginPassword"))
                .sendKeys(TEST_PASSWORD);

        By loginLocator =
                By.cssSelector("#loginForm button[type='submit']");

        WebElement loginButton = wait.until(
                ExpectedConditions.elementToBeClickable(loginLocator));

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'center'});",
                loginButton);

        loginButton = wait.until(
                ExpectedConditions.elementToBeClickable(loginLocator));

        loginButton.click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("bankingSection")));

        closeMessageModalIfVisible();
    }

    // HELPER: Get Balance

    private double getBalance() {

        WebElement balanceElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("balanceAmount")));

        wait.until(
                d -> !balanceElement.getText().trim().isEmpty());

        String balanceText = balanceElement.getText()
                .replace(",", "")
                .trim();

        return Double.parseDouble(balanceText);
    }

    // HELPER: Close Modal If Visible

    private void closeMessageModalIfVisible() {

        if (driver == null) {
            return;
        }

        WebDriverWait shortWait =
                new WebDriverWait(driver, Duration.ofSeconds(2));

        try {
            WebElement modal = shortWait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.id("messageModal")));

            modal.findElement(By.tagName("button")).click();

            wait.until(
                    ExpectedConditions.invisibilityOfElementLocated(
                            By.id("messageModal")));

        } catch (org.openqa.selenium.TimeoutException e) {
            // No visible modal appeared.

        } catch (org.openqa.selenium.NoSuchSessionException e) {
            // Browser session has already closed.
        }
    }
}