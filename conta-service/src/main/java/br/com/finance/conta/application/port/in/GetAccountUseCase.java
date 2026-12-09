package br.com.finance.conta.application.port.in;

import br.com.finance.conta.application.dto.AccountResponse;
import br.com.finance.conta.domain.model.AccountId;

/** Consulta uma conta pelo ID. */
public interface GetAccountUseCase {

    /**
     * Devolve a conta.
     *
     * @throws br.com.finance.conta.domain.exception.AccountNotFoundException se ela não existir
     */
    AccountResponse get(AccountId id);
}
