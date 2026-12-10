package br.com.finance.transacao.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class TransactionIdTest {

    @Test
    void shouldGenerateUniqueIds() {
        // então
        assertThat(TransactionId.newId()).isNotEqualTo(TransactionId.newId());
    }

    @Test
    void shouldWrapUuidAndPrintIt() {
        // dado
        UUID value = UUID.fromString("11111111-2222-4333-8444-555555555555");

        // quando
        TransactionId id = TransactionId.of(value);

        // então
        assertThat(id.value()).isEqualTo(value);
        assertThat(id).hasToString(value.toString());
    }

    @Test
    void shouldRejectNull() {
        // então
        assertThatNullPointerException().isThrownBy(() -> TransactionId.of(null));
    }
}
