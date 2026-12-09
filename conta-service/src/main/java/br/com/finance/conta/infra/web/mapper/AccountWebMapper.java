package br.com.finance.conta.infra.web.mapper;

import br.com.finance.conta.application.dto.AccountResponse;
import br.com.finance.conta.application.dto.CreateAccountCommand;
import br.com.finance.conta.infra.web.request.CreateAccountRequest;
import br.com.finance.conta.infra.web.response.AccountHttpResponse;
import java.util.UUID;

// Tradução entre o contrato HTTP e os DTOs dos casos de uso; sem regra de negócio.
public final class AccountWebMapper {

    private AccountWebMapper() {
    }

    public static CreateAccountCommand toCommand(UUID userId, CreateAccountRequest request) {
        return new CreateAccountCommand(userId, request.name(), request.initialBalance(), request.currency());
    }

    public static AccountHttpResponse toHttpResponse(AccountResponse account) {
        return new AccountHttpResponse(
                account.id(), account.name(), account.balance(), account.currency(), account.createdAt());
    }
}
