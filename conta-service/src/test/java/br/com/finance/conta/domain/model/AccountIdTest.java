package br.com.finance.conta.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class AccountIdTest {

    @Test
    void shouldGenerateDistinctIds() {
        // quando
        AccountId first = AccountId.newId();
        AccountId second = AccountId.newId();

        // então
        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void shouldWrapExistingUuid() {
        // dado
        UUID uuid = UUID.fromString("0b6f6c2e-9d1a-4e3b-a5c7-2f8e9d0c1b2a");

        // quando
        AccountId id = AccountId.of(uuid);

        // então
        assertThat(id.value()).isEqualTo(uuid);
        assertThat(id).hasToString(uuid.toString());
    }

    @Test
    void shouldRejectNullValue() {
        // então
        assertThatNullPointerException().isThrownBy(() -> AccountId.of(null));
    }
}
