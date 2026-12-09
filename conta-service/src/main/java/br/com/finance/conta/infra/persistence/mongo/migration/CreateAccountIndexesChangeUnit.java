package br.com.finance.conta.infra.persistence.mongo.migration;

import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

// Changesets aplicados nunca são editados: mudança de índice vira um novo ChangeUnit.
@ChangeUnit(id = "create-account-indexes", order = "001", author = "finance-api")
public class CreateAccountIndexesChangeUnit {

    static final String COLLECTION = "accounts";
    static final String USER_ID_INDEX = "userId_1";

    // Atende a listagem das contas do usuário, que sempre filtra por userId.
    @Execution
    public void createIndexes(MongoTemplate mongoTemplate) {
        mongoTemplate.indexOps(COLLECTION)
                .createIndex(new Index().on("userId", Sort.Direction.ASC).named(USER_ID_INDEX));
    }

    @RollbackExecution
    public void rollback(MongoTemplate mongoTemplate) {
        mongoTemplate.indexOps(COLLECTION).dropIndex(USER_ID_INDEX);
    }
}
