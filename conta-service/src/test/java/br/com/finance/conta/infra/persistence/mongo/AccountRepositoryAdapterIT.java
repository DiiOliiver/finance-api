package br.com.finance.conta.infra.persistence.mongo;

import static br.com.finance.conta.support.fixtures.AccountFixtures.anAccount;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.finance.conta.domain.model.Account;
import br.com.finance.conta.domain.model.AccountId;
import br.com.finance.conta.infra.persistence.mongo.mapper.AccountDocumentMapper;
import br.com.finance.conta.support.ContainersConfig;
import java.util.UUID;
import org.bson.BsonBinarySubType;
import org.bson.BsonDocument;
import org.bson.Document;
import org.bson.types.Decimal128;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;

@DataMongoTest
@Import({ContainersConfig.class, AccountRepositoryAdapter.class, AccountDocumentMapper.class})
class AccountRepositoryAdapterIT {

    private static final String COLLECTION = "accounts";

    @Autowired
    private AccountRepositoryAdapter adapter;

    @Autowired
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void cleanCollection() {
        mongoTemplate.remove(new Document(), COLLECTION);
    }

    @Test
    void shouldSaveAndFindAccountById() {
        // dado
        Account account = anAccount();

        // quando
        adapter.save(account);

        // então
        assertThat(adapter.findById(account.id()))
                .get()
                .usingRecursiveComparison()
                .isEqualTo(account);
    }

    @Test
    void shouldReturnEmptyWhenAccountDoesNotExist() {
        // dado
        AccountId unknownId = AccountId.of(UUID.fromString("00000000-0000-4000-8000-000000000001"));

        // quando / então
        assertThat(adapter.findById(unknownId)).isEmpty();
    }

    @Test
    void shouldStoreIdsAsStandardUuidBinary() {
        // dado
        Account account = anAccount();

        // quando
        adapter.save(account);

        // então: lido como BsonDocument, o driver não converte o binário de volta para UUID
        BsonDocument raw = mongoTemplate.getCollection(COLLECTION).withDocumentClass(BsonDocument.class).find().first();
        assertThat(raw).isNotNull();
        assertThat(raw.getBinary("_id").getType()).isEqualTo(BsonBinarySubType.UUID_STANDARD.getValue());
        assertThat(raw.getBinary("userId").getType()).isEqualTo(BsonBinarySubType.UUID_STANDARD.getValue());
    }

    @Test
    void shouldStoreBalanceAsDecimal128() {
        // dado
        Account account = anAccount();

        // quando
        adapter.save(account);

        // então
        Document raw = mongoTemplate.getCollection(COLLECTION).find().first();
        assertThat(raw).isNotNull();
        assertThat(raw.get("balance")).isEqualTo(Decimal128.parse("100.00"));
        assertThat(raw.getString("currency")).isEqualTo("BRL");
    }
}
