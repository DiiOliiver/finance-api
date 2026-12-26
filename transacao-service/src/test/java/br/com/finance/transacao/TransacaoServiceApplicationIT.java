package br.com.finance.transacao;

import static br.com.finance.transacao.support.fixtures.TransactionFixtures.ACCOUNT_ID;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.finance.transacao.support.ContainersConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

// Sobe o serviço inteiro, com os adaptadores reais, contra um Mongo real.
@SpringBootTest
@AutoConfigureMockMvc
@Import(ContainersConfig.class)
class TransacaoServiceApplicationIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void cleanUp() {
        mongoTemplate.remove(new Query(), "transactions");
    }

    @Test
    void shouldCreateTransactionIndexesOnStartup() {
        // dado: o contexto subiu e o Mongock rodou os changesets

        // quando
        var indexNames = mongoTemplate.indexOps("transactions").getIndexInfo().stream()
                .map(IndexInfo::getName)
                .toList();

        // então
        assertThat(indexNames).contains("userId_1_occurredOn_-1");
    }

    // Até a E3·T3 a conta não pode ser conferida: o serviço responde 503 e não grava nada.
    @Test
    void shouldAnswerServiceUnavailableWhileAccountClientIsNotAvailable() throws Exception {
        // dado
        String body = """
                {"accountId": "%s", "type": "EXPENSE", "amount": 59.90, "currency": "BRL",
                 "description": "Supermarket", "occurredOn": "2026-01-14"}
                """.formatted(ACCOUNT_ID);

        // quando / então
        mockMvc.perform(post("/transactions")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.detail").value("conta-service is unavailable"));
        assertThat(mongoTemplate.getCollection("transactions").countDocuments()).isZero();
    }

    @Test
    void shouldExposeHealthAndPrometheusEndpoints() throws Exception {
        // dado / quando / então
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mockMvc.perform(get("/actuator/prometheus")).andExpect(status().isOk());
    }
}
