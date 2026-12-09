package br.com.finance.conta.infra.web;

import static br.com.finance.conta.support.fixtures.AccountFixtures.USER_ID;
import static br.com.finance.conta.support.fixtures.AccountFixtures.aCreateAccountCommand;
import static br.com.finance.conta.support.fixtures.AccountFixtures.anAccountResponse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.finance.commons.web.ProblemDetailsHandler;
import br.com.finance.conta.application.port.in.CreateAccountUseCase;
import br.com.finance.conta.application.port.in.GetAccountUseCase;
import br.com.finance.conta.domain.exception.AccountNotFoundException;
import br.com.finance.conta.domain.exception.InvalidAccountException;
import br.com.finance.conta.domain.model.AccountId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// No slice o handler entra por @Import: a auto-configuration do commons não faz parte do @WebMvcTest.
@WebMvcTest(AccountController.class)
@Import(ProblemDetailsHandler.class)
class AccountControllerTest {

    private static final String VALID_BODY = """
            {"name": "Checking account", "initialBalance": 100.00, "currency": "BRL"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateAccountUseCase createAccount;

    @MockitoBean
    private GetAccountUseCase getAccount;

    @Test
    void shouldCreateAccountAndReturnLocation() throws Exception {
        // dado
        var account = anAccountResponse();
        given(createAccount.create(aCreateAccountCommand())).willReturn(account);

        // quando / então
        mockMvc.perform(post("/accounts")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/accounts/" + account.id()))
                .andExpect(jsonPath("$.id").value(account.id().toString()))
                .andExpect(jsonPath("$.name").value("Checking account"))
                .andExpect(jsonPath("$.balance").value(100.00))
                .andExpect(jsonPath("$.currency").value("BRL"))
                .andExpect(jsonPath("$.createdAt").value("2026-01-15T10:00:00Z"))
                .andExpect(jsonPath("$.userId").doesNotExist());
    }

    @Test
    void shouldRejectCreationWithoutUserIdHeader() throws Exception {
        // dado / quando / então
        mockMvc.perform(post("/accounts").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(createAccount);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        """
        {"name": "", "initialBalance": 100.00, "currency": "BRL"}""",
        """
        {"name": "Checking", "initialBalance": -1.00, "currency": "BRL"}""",
        """
        {"name": "Checking", "initialBalance": 10.005, "currency": "BRL"}""",
        """
        {"name": "Checking", "initialBalance": 100.00}"""
    })
    void shouldRejectInvalidCreateRequest(String body) throws Exception {
        // dado / quando / então
        mockMvc.perform(post("/accounts")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
        verifyNoInteractions(createAccount);
    }

    @Test
    void shouldReportValidationMessagesInEnglish() throws Exception {
        // dado
        String body = """
                {"name": "", "initialBalance": 100.00, "currency": "BRL"}
                """;

        // quando / então
        mockMvc.perform(post("/accounts")
                        .header("X-User-Id", USER_ID)
                        .header("Accept-Language", "pt-BR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].message").value("must not be blank"));
    }

    @Test
    void shouldRejectUnknownCurrency() throws Exception {
        // dado
        String body = """
                {"name": "Checking", "initialBalance": 100.00, "currency": "XYZ"}
                """;

        // quando / então
        mockMvc.perform(post("/accounts")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(createAccount);
    }

    @Test
    void shouldReturnUnprocessableContentWhenDomainRejectsAccount() throws Exception {
        // dado
        given(createAccount.create(any())).willThrow(new InvalidAccountException("Account name is required"));

        // quando / então
        mockMvc.perform(post("/accounts")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Account name is required"));
    }

    @Test
    void shouldReturnAccountById() throws Exception {
        // dado
        var account = anAccountResponse();
        given(getAccount.get(AccountId.of(account.id()))).willReturn(account);

        // quando / então
        mockMvc.perform(get("/accounts/{id}", account.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(account.id().toString()))
                .andExpect(jsonPath("$.balance").value(100.00));
        verify(getAccount).get(AccountId.of(account.id()));
    }

    @Test
    void shouldReturnNotFoundWhenAccountDoesNotExist() throws Exception {
        // dado
        var id = AccountId.newId();
        given(getAccount.get(id)).willThrow(new AccountNotFoundException(id));

        // quando / então
        mockMvc.perform(get("/accounts/{id}", id.value()))
                .andExpect(status().isNotFound())
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.instance").value("/accounts/" + id.value()));
    }

    @Test
    void shouldReturnBadRequestForMalformedId() throws Exception {
        // dado / quando / então
        mockMvc.perform(get("/accounts/{id}", "not-a-uuid"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(getAccount);
    }
}
