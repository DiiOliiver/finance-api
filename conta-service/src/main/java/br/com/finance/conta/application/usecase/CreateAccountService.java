package br.com.finance.conta.application.usecase;

import br.com.finance.conta.application.dto.AccountResponse;
import br.com.finance.conta.application.dto.CreateAccountCommand;
import br.com.finance.conta.application.port.in.CreateAccountUseCase;
import br.com.finance.conta.application.port.out.AccountRepositoryPort;
import br.com.finance.conta.domain.model.Account;
import br.com.finance.conta.domain.model.Amount;
import java.time.Clock;
import java.util.Objects;

public class CreateAccountService implements CreateAccountUseCase {

    private final AccountRepositoryPort repository;
    private final Clock clock;

    public CreateAccountService(AccountRepositoryPort repository, Clock clock) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public AccountResponse create(CreateAccountCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        Amount initialBalance = Amount.of(command.initialBalance(), command.currency());
        Account account = Account.create(command.userId(), command.name(), initialBalance, clock);
        return AccountResponse.from(repository.save(account));
    }
}
