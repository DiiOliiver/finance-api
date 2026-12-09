package br.com.finance.conta.application.usecase;

import static br.com.finance.conta.support.fixtures.AccountFixtures.FIXED_CLOCK;
import static br.com.finance.conta.support.fixtures.AccountFixtures.NAME;
import static br.com.finance.conta.support.fixtures.AccountFixtures.NOW;
import static br.com.finance.conta.support.fixtures.AccountFixtures.USER_ID;
import static br.com.finance.conta.support.fixtures.AccountFixtures.aCreateAccountCommand;
import static br.com.finance.conta.support.fixtures.AccountFixtures.brl;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.com.finance.conta.application.dto.AccountResponse;
import br.com.finance.conta.application.dto.CreateAccountCommand;
import br.com.finance.conta.application.port.out.AccountRepositoryPort;
import br.com.finance.conta.domain.exception.InvalidAccountException;
import br.com.finance.conta.domain.model.Account;
import br.com.finance.conta.domain.model.Currency;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateAccountServiceTest {

    @Mock
    private AccountRepositoryPort repository;

    private CreateAccountService service;

    @BeforeEach
    void setUp() {
        service = new CreateAccountService(repository, FIXED_CLOCK);
    }

    @Test
    void shouldSaveNewAccountAndReturnIt() {
        // dado
        when(repository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // quando
        AccountResponse response = service.create(aCreateAccountCommand());

        // então
        ArgumentCaptor<Account> saved = ArgumentCaptor.forClass(Account.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().balance()).isEqualTo(brl("100.00"));
        assertThat(response.id()).isEqualTo(saved.getValue().id().value());
        assertThat(response.userId()).isEqualTo(USER_ID);
        assertThat(response.name()).isEqualTo(NAME);
        assertThat(response.balance()).isEqualByComparingTo("100.00");
        assertThat(response.currency()).isEqualTo(Currency.BRL);
        assertThat(response.createdAt()).isEqualTo(NOW);
    }

    @Test
    void shouldNotSaveWhenInitialBalanceIsNegative() {
        // dado
        var command = new CreateAccountCommand(USER_ID, NAME, new BigDecimal("-1.00"), Currency.BRL);

        // quando / então
        assertThatThrownBy(() -> service.create(command)).isInstanceOf(InvalidAccountException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void shouldNotSaveWhenNameIsBlank() {
        // dado
        var command = new CreateAccountCommand(USER_ID, " ", new BigDecimal("10.00"), Currency.BRL);

        // quando / então
        assertThatThrownBy(() -> service.create(command)).isInstanceOf(InvalidAccountException.class);
        verifyNoInteractions(repository);
    }
}
