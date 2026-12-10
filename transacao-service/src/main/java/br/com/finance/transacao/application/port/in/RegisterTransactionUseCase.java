package br.com.finance.transacao.application.port.in;

import br.com.finance.transacao.application.dto.RegisterTransactionCommand;
import br.com.finance.transacao.application.dto.TransactionResponse;

/** Registra uma receita ou despesa numa conta do usuário. */
public interface RegisterTransactionUseCase {

    /**
     * Valida a transação, confere a conta no conta-service e grava o lançamento.
     *
     * @throws br.com.finance.transacao.domain.exception.InvalidTransactionException se o valor não
     *     for positivo, a descrição for inválida ou a moeda for diferente da moeda da conta
     * @throws br.com.finance.transacao.domain.exception.AccountNotFoundException se a conta não
     *     existir ou não pertencer ao usuário
     */
    TransactionResponse register(RegisterTransactionCommand command);
}
