package br.com.finance.transacao.infra.persistence.mongo;

import static br.com.finance.transacao.support.fixtures.TransactionFixtures.anExpense;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.finance.transacao.domain.model.Transaction;
import br.com.finance.transacao.infra.persistence.mongo.mapper.TransactionDocumentMapper;
import br.com.finance.transacao.support.ContainersConfig;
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
@Import({ContainersConfig.class, TransactionRepositoryAdapter.class, TransactionDocumentMapper.class})
class TransactionRepositoryAdapterIT {

    private static final String COLLECTION = "transactions";

    @Autowired
    private TransactionRepositoryAdapter adapter;

    @Autowired
    private TransactionMongoRepository repository;

    @Autowired
    private TransactionDocumentMapper mapper;

    @Autowired
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void cleanCollection() {
        mongoTemplate.remove(new Document(), COLLECTION);
    }

    @Test
    void shouldSaveAndReadBackSameTransaction() {
        // dado
        Transaction transaction = anExpense();

        // quando
        Transaction saved = adapter.save(transaction);

        // então
        assertThat(saved).usingRecursiveComparison().isEqualTo(transaction);
        assertThat(repository.findById(transaction.id().value()))
                .get()
                .extracting(mapper::toDomain)
                .usingRecursiveComparison()
                .isEqualTo(transaction);
    }

    @Test
    void shouldStoreIdsAsStandardUuidBinary() {
        // dado
        Transaction transaction = anExpense();

        // quando
        adapter.save(transaction);

        // então: lido como BsonDocument, o driver não converte o binário de volta para UUID
        BsonDocument raw = mongoTemplate.getCollection(COLLECTION).withDocumentClass(BsonDocument.class).find().first();
        assertThat(raw).isNotNull();
        assertThat(raw.getBinary("_id").getType()).isEqualTo(BsonBinarySubType.UUID_STANDARD.getValue());
        assertThat(raw.getBinary("accountId").getType()).isEqualTo(BsonBinarySubType.UUID_STANDARD.getValue());
        assertThat(raw.getBinary("userId").getType()).isEqualTo(BsonBinarySubType.UUID_STANDARD.getValue());
    }

    @Test
    void shouldStoreAmountAsDecimal128AndEnumsAsStrings() {
        // dado
        Transaction transaction = anExpense();

        // quando
        adapter.save(transaction);

        // então
        Document raw = mongoTemplate.getCollection(COLLECTION).find().first();
        assertThat(raw).isNotNull();
        assertThat(raw.get("amount")).isEqualTo(Decimal128.parse("59.90"));
        assertThat(raw.getString("currency")).isEqualTo("BRL");
        assertThat(raw.getString("type")).isEqualTo("EXPENSE");
        assertThat(raw.getString("category")).isEqualTo("UNCLASSIFIED");
        assertThat(raw.getString("status")).isEqualTo("ACTIVE");
    }
}
