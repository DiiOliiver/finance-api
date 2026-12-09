package br.com.finance.conta.domain.model;

import static br.com.finance.conta.support.fixtures.AccountFixtures.FIXED_CLOCK;
import static br.com.finance.conta.support.fixtures.AccountFixtures.NAME;
import static br.com.finance.conta.support.fixtures.AccountFixtures.NOW;
import static br.com.finance.conta.support.fixtures.AccountFixtures.USER_ID;
import static br.com.finance.conta.support.fixtures.AccountFixtures.anAccount;
import static br.com.finance.conta.support.fixtures.AccountFixtures.brl;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.finance.commons.exception.BusinessException;
import br.com.finance.conta.domain.exception.InvalidAccountException;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class AccountTest {

    @Test
    void shouldCreateAccountWithGeneratedIdAndClockTime() {
        // quando
        Account account = Account.create(USER_ID, NAME, brl("150.75"), FIXED_CLOCK);

        // então
        assertThat(account.id()).isNotNull();
        assertThat(account.userId()).isEqualTo(USER_ID);
        assertThat(account.name()).isEqualTo(NAME);
        assertThat(account.balance()).isEqualTo(brl("150.75"));
        assertThat(account.currency()).isEqualTo(Currency.BRL);
        assertThat(account.createdAt()).isEqualTo(NOW);
    }

    @Test
    void shouldAcceptZeroInitialBalance() {
        // quando
        Account account = Account.create(USER_ID, NAME, Amount.zero(Currency.USD), FIXED_CLOCK);

        // então
        assertThat(account.balance().isZero()).isTrue();
        assertThat(account.currency()).isEqualTo(Currency.USD);
    }

    @Test
    void shouldStripName() {
        // quando
        Account account = Account.create(USER_ID, "  Savings  ", brl("0"), FIXED_CLOCK);

        // então
        assertThat(account.name()).isEqualTo("Savings");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    void shouldRejectMissingName(String name) {
        // então
        assertThatThrownBy(() -> Account.create(USER_ID, name, brl("10.00"), FIXED_CLOCK))
                .isInstanceOf(InvalidAccountException.class)
                .isInstanceOf(BusinessException.class)
                .hasMessage("Account name is required");
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "-100.00"})
    void shouldRejectNegativeInitialBalance(String value) {
        // então
        assertThatThrownBy(() -> Account.create(USER_ID, NAME, brl(value), FIXED_CLOCK))
                .isInstanceOf(InvalidAccountException.class)
                .hasMessage("Initial balance must not be negative");
    }

    @Test
    void shouldRejectMissingUserId() {
        // então
        assertThatNullPointerException()
                .isThrownBy(() -> Account.create(null, NAME, brl("10.00"), FIXED_CLOCK));
    }

    @Test
    void shouldRestoreWithoutApplyingCreationRules() {
        // dado
        AccountId id = AccountId.of(UUID.fromString("0b6f6c2e-9d1a-4e3b-a5c7-2f8e9d0c1b2a"));
        Instant createdAt = Instant.parse("2025-06-01T12:00:00Z");

        // quando
        Account account = Account.restore(id, USER_ID, NAME, brl("-20.00"), createdAt);

        // então
        assertThat(account.id()).isEqualTo(id);
        assertThat(account.balance()).isEqualTo(brl("-20.00"));
        assertThat(account.createdAt()).isEqualTo(createdAt);
    }

    @Test
    void shouldCompareAccountsById() {
        // dado
        Account account = anAccount();
        Account sameIdOtherState = Account.restore(
                account.id(), USER_ID, "Other name", brl("999.00"), NOW);

        // então
        assertThat(account).isEqualTo(sameIdOtherState).hasSameHashCodeAs(sameIdOtherState);
        assertThat(account).isNotEqualTo(anAccount());
    }
}
