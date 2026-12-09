package br.com.finance.conta.infra.persistence.mongo.mapper;

import static br.com.finance.conta.support.fixtures.AccountFixtures.anAccount;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.finance.conta.domain.model.Account;
import br.com.finance.conta.infra.persistence.mongo.AccountDocument;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class AccountDocumentMapperTest {

    private final AccountDocumentMapper mapper = new AccountDocumentMapper();

    @Test
    void shouldMapAccountToDocument() {
        // dado
        Account account = anAccount();

        // quando
        AccountDocument document = mapper.toDocument(account);

        // então
        assertThat(document.id()).isEqualTo(account.id().value());
        assertThat(document.userId()).isEqualTo(account.userId());
        assertThat(document.name()).isEqualTo(account.name());
        assertThat(document.balance()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(document.currency()).isEqualTo("BRL");
        assertThat(document.createdAt()).isEqualTo(account.createdAt());
    }

    @Test
    void shouldRestoreSameAccountFromDocument() {
        // dado
        Account account = anAccount();
        AccountDocument document = mapper.toDocument(account);

        // quando
        Account restored = mapper.toDomain(document);

        // então
        assertThat(restored).usingRecursiveComparison().isEqualTo(account);
    }
}
