package br.com.finance.transacao.infra.web;

import static br.com.finance.transacao.support.fixtures.TransactionFixtures.ACCOUNT_ID;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.USER_ID;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.anAccountSummary;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.finance.transacao.application.port.out.AccountClientPort;
import br.com.finance.transacao.support.ContainersConfig;
import com.jayway.jsonpath.JsonPath;
import java.util.Optional;
import java.util.UUID;
import org.bson.BsonBinarySubType;
import org.bson.BsonDocument;
import org.bson.types.Decimal128;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// Fluxo completo: HTTP → caso de uso → Mongo real. Só a conta é simulada: o cliente HTTP chega na E3·T3.
@SpringBootTest
@AutoConfigureMockMvc
@Import(ContainersConfig.class)
class TransactionControllerIT {

    private static final String BODY = """
            {"accountId": "%s", "type": "EXPENSE", "amount": 59.90, "currency": "BRL",
             "description": "Supermarket", "occurredOn": "2026-01-14"}
            """.formatted(ACCOUNT_ID);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MongoTemplate mongoTemplate;

    @MockitoBean
    private AccountClientPort accounts;

    @BeforeEach
    void cleanUp() {
        mongoTemplate.remove(new Query(), "transactions");
    }

    @Test
    void shouldRegisterTransactionAndStoreItInMongo() throws Exception {
        // dado
        given(accounts.findById(ACCOUNT_ID)).willReturn(Optional.of(anAccountSummary()));

        // quando
        String created = mockMvc.perform(post("/transactions")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.category").value("UNCLASSIFIED"))
                .andReturn().getResponse().getContentAsString();
        UUID id = UUID.fromString(JsonPath.read(created, "$.id"));

        // então
        BsonDocument stored = mongoTemplate.getCollection("transactions")
                .withDocumentClass(BsonDocument.class)
                .find()
                .first();
        assertThat(stored).isNotNull();
        assertThat(stored.getBinary("_id").getType()).isEqualTo(BsonBinarySubType.UUID_STANDARD.getValue());
        assertThat(stored.getBinary("_id").asUuid()).isEqualTo(id);
        assertThat(stored.getBinary("userId").asUuid()).isEqualTo(USER_ID);
        assertThat(stored.getDecimal128("amount").getValue()).isEqualTo(Decimal128.parse("59.90"));
    }

    @Test
    void shouldAnswerProblemDetailsAndStoreNothingWhenAccountDoesNotExist() throws Exception {
        // dado
        given(accounts.findById(ACCOUNT_ID)).willReturn(Optional.empty());

        // quando / então
        mockMvc.perform(post("/transactions")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Account not found: " + ACCOUNT_ID));
        assertThat(mongoTemplate.getCollection("transactions").countDocuments()).isZero();
    }
}
