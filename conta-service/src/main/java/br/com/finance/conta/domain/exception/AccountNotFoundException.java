package br.com.finance.conta.domain.exception;

import br.com.finance.commons.exception.ResourceNotFoundException;
import br.com.finance.conta.domain.model.AccountId;

public class AccountNotFoundException extends ResourceNotFoundException {

    public AccountNotFoundException(AccountId id) {
        super("Account not found: " + id);
    }
}
