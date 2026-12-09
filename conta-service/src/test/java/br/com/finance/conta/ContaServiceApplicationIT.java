package br.com.finance.conta;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.finance.conta.support.ContainersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexInfo;

// Sobe o serviço inteiro contra um Mongo real: contexto, adaptadores e changesets do Mongock.
@SpringBootTest
@Import(ContainersConfig.class)
class ContaServiceApplicationIT {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Test
    void shouldCreateAccountIndexesOnStartup() {
        // dado: o contexto subiu e o Mongock rodou os changesets

        // quando
        var indexNames = mongoTemplate.indexOps("accounts").getIndexInfo().stream()
                .map(IndexInfo::getName)
                .toList();

        // então
        assertThat(indexNames).contains("userId_1");
    }
}
