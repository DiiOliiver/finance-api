package br.com.finance.transacao.infra.web;

import static br.com.finance.transacao.support.fixtures.TransactionFixtures.ACCOUNT_ID;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.USER_ID;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.aRegisterTransactionCommand;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.aTransactionResponse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.finance.commons.exception.ServiceUnavailableException;
import br.com.finance.commons.web.ProblemDetailsHandler;
import br.com.finance.transacao.application.port.in.RegisterTransactionUseCase;
import br.com.finance.transacao.domain.exception.AccountNotFoundException;
import br.com.finance.transacao.domain.exception.InvalidTransactionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

// No slice o handler entra por @Import: a auto-configuration do commons não faz parte do @WebMvcTest.
@WebMvcTest(TransactionController.class)
@Import(ProblemDetailsHandler.class)
class TransactionControllerTest {

    private static final String VALID_BODY = """
            {"accountId": "%s", "type": "EXPENSE", "amount": 59.90, "currency": "BRL",
             "description": "Supermarket", "occurredOn": "2026-01-14"}
            """.formatted(ACCOUNT_ID);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegisterTransactionUseCase registerTransaction;

    @Test
    void shouldRegisterTransactionAndReturnLocation() throws Exception {
        // dado
        var transaction = aTransactionResponse();
        given(registerTransaction.register(aRegisterTransactionCommand())).willReturn(transaction);

        // quando / então
        mockMvc.perform(post("/transactions")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/transactions/" + transaction.id()))
                .andExpect(jsonPath("$.id").value(transaction.id().toString()))
                .andExpect(jsonPath("$.accountId").value(ACCOUNT_ID.toString()))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.amount").value(59.90))
                .andExpect(jsonPath("$.currency").value("BRL"))
                .andExpect(jsonPath("$.description").value("Supermarket"))
                .andExpect(jsonPath("$.occurredOn").value("2026-01-14"))
                .andExpect(jsonPath("$.category").value("UNCLASSIFIED"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.createdAt").value("2026-01-15T10:00:00Z"))
                .andExpect(jsonPath("$.userId").doesNotExist());
    }

    @Test
    void shouldRejectRegistrationWithoutUserIdHeader() throws Exception {
        // dado / quando / então
        mockMvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(registerTransaction);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        """
        {"type": "EXPENSE", "amount": 59.90, "currency": "BRL", "description": "Supermarket",
         "occurredOn": "2026-01-14"}""",
        """
        {"accountId": "3c4d5e6f-7a8b-4c9d-8e0f-1a2b3c4d5e6f", "type": "EXPENSE", "amount": 0,
         "currency": "BRL", "description": "Supermarket", "occurredOn": "2026-01-14"}""",
        """
        {"accountId": "3c4d5e6f-7a8b-4c9d-8e0f-1a2b3c4d5e6f", "type": "EXPENSE", "amount": 10.005,
         "currency": "BRL", "description": "Supermarket", "occurredOn": "2026-01-14"}""",
        """
        {"accountId": "3c4d5e6f-7a8b-4c9d-8e0f-1a2b3c4d5e6f", "type": "EXPENSE", "amount": 59.90,
         "currency": "BRL", "description": " ", "occurredOn": "2026-01-14"}""",
        """
        {"accountId": "3c4d5e6f-7a8b-4c9d-8e0f-1a2b3c4d5e6f", "amount": 59.90, "currency": "BRL",
         "description": "Supermarket", "occurredOn": "2026-01-14"}""",
        """
        {"accountId": "3c4d5e6f-7a8b-4c9d-8e0f-1a2b3c4d5e6f", "type": "EXPENSE", "amount": 59.90,
         "currency": "BRL", "description": "Supermarket"}"""
    })
    void shouldRejectInvalidRegisterRequest(String body) throws Exception {
        // dado / quando / então
        mockMvc.perform(post("/transactions")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
        verifyNoInteractions(registerTransaction);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"type\": \"TRANSFER\"", "\"currency\": \"XYZ\"", "\"occurredOn\": \"14/01/2026\""})
    void shouldRejectUnreadableValues(String invalidField) throws Exception {
        // dado
        String body = """
                {"accountId": "%s", "type": "EXPENSE", "amount": 59.90, "currency": "BRL",
                 "description": "Supermarket", "occurredOn": "2026-01-14", %s}
                """.formatted(ACCOUNT_ID, invalidField);

        // quando / então
        mockMvc.perform(post("/transactions")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(registerTransaction);
    }

    @Test
    void shouldReturnNotFoundWhenAccountDoesNotExist() throws Exception {
        // dado
        given(registerTransaction.register(any())).willThrow(new AccountNotFoundException(ACCOUNT_ID));

        // quando / então
        mockMvc.perform(post("/transactions")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Account not found: " + ACCOUNT_ID))
                .andExpect(jsonPath("$.instance").value("/transactions"));
    }

    @Test
    void shouldReturnUnprocessableContentWhenDomainRejectsTransaction() throws Exception {
        // dado
        given(registerTransaction.register(any()))
                .willThrow(new InvalidTransactionException("Transaction currency must match account currency"));

        // quando / então
        mockMvc.perform(post("/transactions")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Transaction currency must match account currency"));
    }

    @Test
    void shouldReturnServiceUnavailableWhenAccountServiceIsDown() throws Exception {
        // dado
        given(registerTransaction.register(any()))
                .willThrow(new ServiceUnavailableException("conta-service is unavailable"));

        // quando / então
        mockMvc.perform(post("/transactions")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().string("Retry-After", "30"));
    }
}
