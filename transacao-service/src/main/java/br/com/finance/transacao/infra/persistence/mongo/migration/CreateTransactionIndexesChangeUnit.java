package br.com.finance.transacao.infra.persistence.mongo.migration;

import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

// Changesets aplicados nunca são editados: mudança de índice vira um novo ChangeUnit.
@ChangeUnit(id = "create-transaction-indexes", order = "001", author = "finance-api")
public class CreateTransactionIndexesChangeUnit {

    static final String COLLECTION = "transactions";
    static final String USER_ID_OCCURRED_ON_INDEX = "userId_1_occurredOn_-1";

    // Atende o extrato do usuário: filtra sempre por userId e ordena da data mais recente para a mais antiga.
    @Execution
    public void createIndexes(MongoTemplate mongoTemplate) {
        mongoTemplate.indexOps(COLLECTION).createIndex(new Index()
                .on("userId", Sort.Direction.ASC)
                .on("occurredOn", Sort.Direction.DESC)
                .named(USER_ID_OCCURRED_ON_INDEX));
    }

    @RollbackExecution
    public void rollback(MongoTemplate mongoTemplate) {
        mongoTemplate.indexOps(COLLECTION).dropIndex(USER_ID_OCCURRED_ON_INDEX);
    }
}
