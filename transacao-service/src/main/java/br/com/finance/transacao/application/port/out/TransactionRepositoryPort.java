package br.com.finance.transacao.application.port.out;

import br.com.finance.transacao.domain.model.Transaction;

/**
 * Persistência das transações. A implementação fica na infra (MongoDB), e o caso de uso só conhece
 * esta interface.
 */
public interface TransactionRepositoryPort {

    /** Grava a transação (inclusão ou atualização) e devolve a versão persistida. */
    Transaction save(Transaction transaction);
}
