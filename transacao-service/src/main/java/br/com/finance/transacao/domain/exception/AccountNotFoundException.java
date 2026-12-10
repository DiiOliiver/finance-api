package br.com.finance.transacao.domain.exception;

import br.com.finance.commons.exception.ResourceNotFoundException;
import java.util.UUID;

// Também usada quando a conta é de outro usuário, para não revelar que o ID existe.
public class AccountNotFoundException extends ResourceNotFoundException {

    public AccountNotFoundException(UUID accountId) {
        super("Account not found: " + accountId);
    }
}
