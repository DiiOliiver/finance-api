package br.com.finance.transacao.domain.exception;

import br.com.finance.commons.exception.BusinessException;

public class InvalidTransactionException extends BusinessException {

    public InvalidTransactionException(String message) {
        super(message);
    }
}
