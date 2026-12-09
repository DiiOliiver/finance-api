package br.com.finance.conta.infra.persistence.mongo;

import br.com.finance.conta.application.port.out.AccountRepositoryPort;
import br.com.finance.conta.domain.model.Account;
import br.com.finance.conta.domain.model.AccountId;
import br.com.finance.conta.infra.persistence.mongo.mapper.AccountDocumentMapper;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class AccountRepositoryAdapter implements AccountRepositoryPort {

    private final AccountMongoRepository repository;
    private final AccountDocumentMapper mapper;

    AccountRepositoryAdapter(AccountMongoRepository repository, AccountDocumentMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Account save(Account account) {
        AccountDocument saved = repository.save(mapper.toDocument(account));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Account> findById(AccountId id) {
        return repository.findById(id.value()).map(mapper::toDomain);
    }
}
