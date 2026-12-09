package br.com.finance.conta.application.dto;

import br.com.finance.conta.domain.model.Account;
import br.com.finance.conta.domain.model.Currency;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

// Visão de leitura da conta: a entidade não sai da camada application.
public record AccountResponse(
        UUID id, UUID userId, String name, BigDecimal balance, Currency currency, Instant createdAt) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.id().value(),
                account.userId(),
                account.name(),
                account.balance().value(),
                account.currency(),
                account.createdAt());
    }
}
