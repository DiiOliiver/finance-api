package br.com.finance.transacao.application.usecase;

import static br.com.finance.transacao.support.fixtures.TransactionFixtures.ACCOUNT_ID;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.DESCRIPTION;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.FIXED_CLOCK;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.NOW;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.OCCURRED_ON;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.OTHER_USER_ID;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.USER_ID;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.aRegisterTransactionCommand;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.anAccountSummary;
import static br.com.finance.transacao.support.fixtures.TransactionFixtures.brl;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.com.finance.transacao.application.dto.AccountSummary;
import br.com.finance.transacao.application.dto.RegisterTransactionCommand;
import br.com.finance.transacao.application.dto.TransactionResponse;
import br.com.finance.transacao.application.port.out.AccountClientPort;
import br.com.finance.transacao.application.port.out.TransactionRepositoryPort;
import br.com.finance.transacao.domain.exception.AccountNotFoundException;
import br.com.finance.transacao.domain.exception.InvalidTransactionException;
import br.com.finance.transacao.domain.model.Category;
import br.com.finance.transacao.domain.model.Currency;
import br.com.finance.transacao.domain.model.Transaction;
import br.com.finance.transacao.domain.model.TransactionStatus;
import br.com.finance.transacao.domain.model.TransactionType;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegisterTransactionServiceTest {

    @Mock
    private AccountClientPort accounts;

    @Mock
    private TransactionRepositoryPort repository;

    private RegisterTransactionService service;

    @BeforeEach
    void setUp() {
        service = new RegisterTransactionService(accounts, repository, FIXED_CLOCK);
    }

    @Test
    void shouldSaveTransactionWhenAccountBelongsToUser() {
        // dado
        when(accounts.findById(ACCOUNT_ID)).thenReturn(Optional.of(anAccountSummary()));
        when(repository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // quando
        TransactionResponse response = service.register(aRegisterTransactionCommand());

        // então
        ArgumentCaptor<Transaction> saved = ArgumentCaptor.forClass(Transaction.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().amount()).isEqualTo(brl("59.90"));
        assertThat(response.id()).isEqualTo(saved.getValue().id().value());
        assertThat(response.accountId()).isEqualTo(ACCOUNT_ID);
        assertThat(response.userId()).isEqualTo(USER_ID);
        assertThat(response.type()).isEqualTo(TransactionType.EXPENSE);
        assertThat(response.amount()).isEqualByComparingTo("59.90");
        assertThat(response.currency()).isEqualTo(Currency.BRL);
        assertThat(response.description()).isEqualTo(DESCRIPTION);
        assertThat(response.occurredOn()).isEqualTo(OCCURRED_ON);
        assertThat(response.category()).isEqualTo(Category.UNCLASSIFIED);
        assertThat(response.status()).isEqualTo(TransactionStatus.ACTIVE);
        assertThat(response.createdAt()).isEqualTo(NOW);
    }

    @Test
    void shouldNotSaveWhenAccountDoesNotExist() {
        // dado
        when(accounts.findById(ACCOUNT_ID)).thenReturn(Optional.empty());

        // quando / então
        assertThatThrownBy(() -> service.register(aRegisterTransactionCommand()))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining(ACCOUNT_ID.toString());
        verifyNoInteractions(repository);
    }

    @Test
    void shouldNotSaveWhenAccountBelongsToAnotherUser() {
        // dado
        var otherUsersAccount = new AccountSummary(ACCOUNT_ID, OTHER_USER_ID, Currency.BRL);
        when(accounts.findById(ACCOUNT_ID)).thenReturn(Optional.of(otherUsersAccount));

        // quando / então
        assertThatThrownBy(() -> service.register(aRegisterTransactionCommand()))
                .isInstanceOf(AccountNotFoundException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void shouldNotSaveWhenCurrencyDiffersFromAccount() {
        // dado
        var dollarAccount = new AccountSummary(ACCOUNT_ID, USER_ID, Currency.USD);
        when(accounts.findById(ACCOUNT_ID)).thenReturn(Optional.of(dollarAccount));

        // quando / então
        assertThatThrownBy(() -> service.register(aRegisterTransactionCommand()))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction currency must match account currency");
        verifyNoInteractions(repository);
    }

    @Test
    void shouldNotCallAccountServiceWhenTransactionIsInvalid() {
        // dado
        var command = new RegisterTransactionCommand(
                USER_ID, ACCOUNT_ID, TransactionType.EXPENSE, new BigDecimal("0.00"), Currency.BRL, DESCRIPTION,
                OCCURRED_ON);

        // quando / então
        assertThatThrownBy(() -> service.register(command)).isInstanceOf(InvalidTransactionException.class);
        verifyNoInteractions(accounts, repository);
    }
}
