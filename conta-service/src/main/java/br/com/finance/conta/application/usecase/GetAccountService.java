package br.com.finance.conta.application.usecase;

import br.com.finance.conta.application.dto.AccountResponse;
import br.com.finance.conta.application.port.in.GetAccountUseCase;
import br.com.finance.conta.application.port.out.AccountRepositoryPort;
import br.com.finance.conta.domain.exception.AccountNotFoundException;
import br.com.finance.conta.domain.model.AccountId;
import java.util.Objects;

public class GetAccountService implements GetAccountUseCase {

    private final AccountRepositoryPort repository;

    public GetAccountService(AccountRepositoryPort repository) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
    }

    @Override
    public AccountResponse get(AccountId id) {
        Objects.requireNonNull(id, "id must not be null");
        return repository.findById(id)
                .map(AccountResponse::from)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }
}
