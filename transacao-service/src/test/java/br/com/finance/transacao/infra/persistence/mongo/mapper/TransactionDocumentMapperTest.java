package br.com.finance.transacao.infra.persistence.mongo.mapper;

import static br.com.finance.transacao.support.fixtures.TransactionFixtures.anExpense;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.finance.transacao.domain.model.Transaction;
import br.com.finance.transacao.infra.persistence.mongo.TransactionDocument;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TransactionDocumentMapperTest {

    private final TransactionDocumentMapper mapper = new TransactionDocumentMapper();

    @Test
    void shouldMapTransactionToDocument() {
        // dado
        Transaction transaction = anExpense();

        // quando
        TransactionDocument document = mapper.toDocument(transaction);

        // então
        assertThat(document.id()).isEqualTo(transaction.id().value());
        assertThat(document.accountId()).isEqualTo(transaction.accountId());
        assertThat(document.userId()).isEqualTo(transaction.userId());
        assertThat(document.type()).isEqualTo("EXPENSE");
        assertThat(document.amount()).isEqualByComparingTo(new BigDecimal("59.90"));
        assertThat(document.currency()).isEqualTo("BRL");
        assertThat(document.description()).isEqualTo(transaction.description());
        assertThat(document.occurredOn()).isEqualTo(transaction.occurredOn());
        assertThat(document.category()).isEqualTo("UNCLASSIFIED");
        assertThat(document.status()).isEqualTo("ACTIVE");
        assertThat(document.createdAt()).isEqualTo(transaction.createdAt());
    }

    @Test
    void shouldRestoreSameTransactionFromDocument() {
        // dado
        Transaction transaction = anExpense();
        TransactionDocument document = mapper.toDocument(transaction);

        // quando
        Transaction restored = mapper.toDomain(document);

        // então
        assertThat(restored).usingRecursiveComparison().isEqualTo(transaction);
    }
}
