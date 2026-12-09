package br.com.finance.conta.application.port.in;

import br.com.finance.conta.application.dto.AccountResponse;
import br.com.finance.conta.application.dto.CreateAccountCommand;

/** Abre uma conta para o usuário com um saldo inicial. */
public interface CreateAccountUseCase {

    /**
     * Cria e grava a conta.
     *
     * @throws br.com.finance.conta.domain.exception.InvalidAccountException se o nome estiver
     *     vazio ou o saldo inicial for negativo
     */
    AccountResponse create(CreateAccountCommand command);
}
