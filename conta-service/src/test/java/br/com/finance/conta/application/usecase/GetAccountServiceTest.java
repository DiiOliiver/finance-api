package br.com.finance.conta.application.usecase;

import static br.com.finance.conta.support.fixtures.AccountFixtures.anAccount;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import br.com.finance.conta.application.dto.AccountResponse;
import br.com.finance.conta.application.port.out.AccountRepositoryPort;
import br.com.finance.conta.domain.exception.AccountNotFoundException;
import br.com.finance.conta.domain.model.Account;
import br.com.finance.conta.domain.model.AccountId;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetAccountServiceTest {

    @Mock
    private AccountRepositoryPort repository;

    private GetAccountService service;

    @BeforeEach
    void setUp() {
        service = new GetAccountService(repository);
    }

    @Test
    void shouldReturnAccountWhenItExists() {
        // dado
        Account account = anAccount();
        when(repository.findById(account.id())).thenReturn(Optional.of(account));

        // quando
        AccountResponse response = service.get(account.id());

        // então
        assertThat(response).isEqualTo(AccountResponse.from(account));
    }

    @Test
    void shouldThrowWhenAccountDoesNotExist() {
        // dado
        AccountId id = AccountId.of(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        when(repository.findById(id)).thenReturn(Optional.empty());

        // quando / então
        assertThatThrownBy(() -> service.get(id))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining(id.toString());
    }
}
