package br.com.finance.conta.domain.exception;

import br.com.finance.commons.exception.BusinessException;

public class InvalidAccountException extends BusinessException {

    public InvalidAccountException(String message) {
        super(message);
    }
}
