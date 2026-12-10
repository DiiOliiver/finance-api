package br.com.finance.transacao.domain.model;

import static br.com.finance.transacao.support.fixtures.TransactionFixtures.ACCOUNT_ID;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.DESCRIPTION;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.FIXED_CLOCK;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.NOW;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.OCCURRED_ON;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.USER_ID;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.anExpense;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.brl;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.finance.transacao.domain.exception.InvalidTransactionException;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class TransactionTest {

    @ParameterizedTest
    @EnumSource(TransactionType.class)
    void shouldCreateActiveAndUnclassifiedTransaction(TransactionType type) {
        // quando
        Transaction transaction = Transaction.create(
                ACCOUNT_ID, USER_ID, type, brl("59.90"), DESCRIPTION, OCCURRED_ON, FIXED_CLOCK);

        // então
        assertThat(transaction.id()).isNotNull();
        assertThat(transaction.accountId()).isEqualTo(ACCOUNT_ID);
        assertThat(transaction.userId()).isEqualTo(USER_ID);
        assertThat(transaction.type()).isEqualTo(type);
        assertThat(transaction.amount()).isEqualTo(brl("59.90"));
        assertThat(transaction.currency()).isEqualTo(Currency.BRL);
        assertThat(transaction.description()).isEqualTo(DESCRIPTION);
        assertThat(transaction.occurredOn()).isEqualTo(OCCURRED_ON);
        assertThat(transaction.category()).isEqualTo(Category.UNCLASSIFIED);
        assertThat(transaction.status()).isEqualTo(TransactionStatus.ACTIVE);
        assertThat(transaction.isReversed()).isFalse();
        assertThat(transaction.createdAt()).isEqualTo(NOW);
    }

    @Test
    void shouldGenerateDifferentIds() {
        // então
        assertThat(anExpense().id()).isNotEqualTo(anExpense().id());
    }

    @Test
    void shouldStripDescription() {
        // quando
        Transaction transaction = Transaction.create(
                ACCOUNT_ID, USER_ID, TransactionType.EXPENSE, brl("1.00"), "  Bakery  ", OCCURRED_ON, FIXED_CLOCK);

        // então
        assertThat(transaction.description()).isEqualTo("Bakery");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "0.004", "-0.01", "-10"})
    void shouldRejectAmountThatIsNotPositive(String value) {
        // então
        assertThatThrownBy(() -> Transaction.create(
                        ACCOUNT_ID, USER_ID, TransactionType.EXPENSE, brl(value), DESCRIPTION, OCCURRED_ON, FIXED_CLOCK))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction amount must be greater than zero");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void shouldRejectBlankDescription(String description) {
        // então
        assertThatThrownBy(() -> Transaction.create(
                        ACCOUNT_ID, USER_ID, TransactionType.INCOME, brl("10.00"), description, OCCURRED_ON, FIXED_CLOCK))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction description is required");
    }

    @Test
    void shouldAcceptDescriptionWithMaxLength() {
        // quando
        Transaction transaction = Transaction.create(
                ACCOUNT_ID, USER_ID, TransactionType.INCOME, brl("10.00"), "a".repeat(140), OCCURRED_ON, FIXED_CLOCK);

        // então
        assertThat(transaction.description()).hasSize(140);
    }

    @Test
    void shouldRejectDescriptionLongerThanMaxLength() {
        // então
        assertThatThrownBy(() -> Transaction.create(
                        ACCOUNT_ID, USER_ID, TransactionType.INCOME, brl("10.00"), "a".repeat(141), OCCURRED_ON, FIXED_CLOCK))
                .isInstanceOf(InvalidTransactionException.class);
    }

    @Test
    void shouldRejectMissingRequiredFields() {
        // então
        assertThatNullPointerException().isThrownBy(() -> Transaction.create(
                null, USER_ID, TransactionType.EXPENSE, brl("1.00"), DESCRIPTION, OCCURRED_ON, FIXED_CLOCK));
        assertThatNullPointerException().isThrownBy(() -> Transaction.create(
                ACCOUNT_ID, null, TransactionType.EXPENSE, brl("1.00"), DESCRIPTION, OCCURRED_ON, FIXED_CLOCK));
        assertThatNullPointerException().isThrownBy(() -> Transaction.create(
                ACCOUNT_ID, USER_ID, null, brl("1.00"), DESCRIPTION, OCCURRED_ON, FIXED_CLOCK));
        assertThatNullPointerException().isThrownBy(() -> Transaction.create(
                ACCOUNT_ID, USER_ID, TransactionType.EXPENSE, null, DESCRIPTION, OCCURRED_ON, FIXED_CLOCK));
        assertThatNullPointerException().isThrownBy(() -> Transaction.create(
                ACCOUNT_ID, USER_ID, TransactionType.EXPENSE, brl("1.00"), DESCRIPTION, null, FIXED_CLOCK));
        assertThatNullPointerException().isThrownBy(() -> Transaction.create(
                ACCOUNT_ID, USER_ID, TransactionType.EXPENSE, brl("1.00"), DESCRIPTION, OCCURRED_ON, null));
    }

    @Test
    void shouldRestoreStateWithoutReapplyingCreationRules() {
        // dado
        TransactionId id = TransactionId.of(UUID.fromString("11111111-2222-4333-8444-555555555555"));
        Instant createdAt = Instant.parse("2025-12-01T08:00:00Z");

        // quando
        Transaction transaction = Transaction.restore(
                id,
                ACCOUNT_ID,
                USER_ID,
                TransactionType.EXPENSE,
                brl("59.90"),
                DESCRIPTION,
                OCCURRED_ON,
                Category.FOOD,
                TransactionStatus.REVERSED,
                createdAt);

        // então
        assertThat(transaction.id()).isEqualTo(id);
        assertThat(transaction.category()).isEqualTo(Category.FOOD);
        assertThat(transaction.status()).isEqualTo(TransactionStatus.REVERSED);
        assertThat(transaction.isReversed()).isTrue();
        assertThat(transaction.createdAt()).isEqualTo(createdAt);
    }
}
