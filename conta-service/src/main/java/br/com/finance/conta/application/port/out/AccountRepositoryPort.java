package br.com.finance.conta.application.port.out;

import br.com.finance.conta.domain.model.Account;
import br.com.finance.conta.domain.model.AccountId;
import java.util.Optional;

/**
 * Persistência das contas. A implementação fica na infra (MongoDB), e o caso de uso só conhece
 * esta interface.
 */
public interface AccountRepositoryPort {

    /** Grava a conta (inclusão ou atualização) e devolve a versão persistida. */
    Account save(Account account);

    /** Busca a conta pelo ID; vazio quando ela não existe. */
    Optional<Account> findById(AccountId id);
}
