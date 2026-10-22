package com.banking.banking_application;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;



@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

    @Mock
    private AccountService accountService;

    @Mock
    private UserService userService;

    @Mock
    private org.springframework.security.authentication.AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ExcelStatementService excelStatementService;

    @Mock
    private PdfStatementService pdfStatementService;

    @Mock
    private org.springframework.context.MessageSource messageSource;

    @Mock
    private TranslationService translationService;

    @InjectMocks
    private AccountController accountController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();
    }

    @Test
    void testGetBalanceReturnsCorrectValue() throws Exception {
        int userId = 1;
        double expectedBalance = 1500.00;

        when(accountService.getBalance(userId)).thenReturn(expectedBalance);

        mockMvc.perform(get("/account/balance")
                .sessionAttr("userId", userId))
                .andExpect(status().isOk())
                .andExpect(content().string("1500.0"));

        verify(accountService).getBalance(userId);
    }

    @Test
    void testGetBalanceCallsServiceWithLoggedInUser() throws Exception {
        int userId = 5;

        when(accountService.getBalance(userId)).thenReturn(2500.00);

        mockMvc.perform(get("/account/balance")
                .sessionAttr("userId", userId))
                .andExpect(status().isOk());

        verify(accountService).getBalance(5);
    }
}