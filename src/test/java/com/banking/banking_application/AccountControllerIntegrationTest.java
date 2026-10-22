package com.banking.banking_application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(
webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@AutoConfigureTestRestTemplate
class AccountControllerIntegrationTest {

@Autowired
private TestRestTemplate restTemplate;

@Test
void testGetBalanceReturnsCorrectValue() {

    // Log in as the user whose account balance is 1500.00
    String sessionCookie = loginAndGetSessionCookie(
        "test2@gmail.com",
        "123123"
    );

    // Send the balance request using the authenticated session
    HttpHeaders headers = new HttpHeaders();
    headers.add(HttpHeaders.COOKIE, sessionCookie);

    HttpEntity<Void> request = new HttpEntity<>(headers);

    ResponseEntity<String> response =
        restTemplate.exchange(
            "/account/balance",
            HttpMethod.GET,
            request,
            String.class
        );

    // Verify the actual HTTP response
    assertEquals(
        HttpStatus.OK,
        response.getStatusCode()
    );

    assertEquals(
        "1500.0",
        response.getBody()
    );
}

private String loginAndGetSessionCookie(String email, String password) {

    Map<String, String> loginRequest = Map.of(
        "email", email,
        "password", password
    );

    ResponseEntity<String> loginResponse =
        restTemplate.postForEntity(
            "/account/login",
            loginRequest,
            String.class
        );

    assertEquals(HttpStatus.OK, loginResponse.getStatusCode());

    String setCookie = loginResponse.getHeaders()
        .getFirst(HttpHeaders.SET_COOKIE);

    assertNotNull(setCookie, "Login response should contain a session cookie");

    return setCookie.split(";", 2)[0];
}
}