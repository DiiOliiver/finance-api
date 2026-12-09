package br.com.finance.conta.infra.web;

import static br.com.finance.conta.support.fixtures.AccountFixtures.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.finance.conta.support.ContainersConfig;
import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.bson.BsonBinarySubType;
import org.bson.BsonDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

// Fluxo completo: HTTP → caso de uso → Mongo real, com o handler vindo da auto-configuration do commons.
@SpringBootTest
@AutoConfigureMockMvc
@Import(ContainersConfig.class)
class AccountControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void cleanUp() {
        mongoTemplate.remove(new Query(), "accounts");
    }

    @Test
    void shouldCreateAndFetchAccountStoringUuidAsStandardBinary() throws Exception {
        // dado
        String body = """
                {"name": "Checking account", "initialBalance": 250.50, "currency": "BRL"}
                """;

        // quando
        String created = mockMvc.perform(post("/accounts")
                        .header("X-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        UUID id = UUID.fromString(JsonPath.read(created, "$.id"));

        // então
        mockMvc.perform(get("/accounts/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Checking account"))
                .andExpect(jsonPath("$.balance").value(250.50));
        BsonDocument stored = mongoTemplate.getCollection("accounts")
                .withDocumentClass(BsonDocument.class)
                .find()
                .first();
        assertThat(stored).isNotNull();
        assertThat(stored.getBinary("_id").getType()).isEqualTo(BsonBinarySubType.UUID_STANDARD.getValue());
        assertThat(stored.getBinary("_id").asUuid()).isEqualTo(id);
    }

    @Test
    void shouldAnswerProblemDetailsWhenAccountDoesNotExist() throws Exception {
        // dado
        UUID unknownId = UUID.fromString("00000000-0000-4000-8000-000000000001");

        // quando / então
        mockMvc.perform(get("/accounts/{id}", unknownId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Account not found: " + unknownId));
    }

    @Test
    void shouldExposeHealthAndPrometheusEndpoints() throws Exception {
        // dado / quando / então
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mockMvc.perform(get("/actuator/prometheus")).andExpect(status().isOk());
    }
}
