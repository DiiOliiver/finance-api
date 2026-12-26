package br.com.finance.transacao.support.fixtures;

import br.com.finance.transacao.application.dto.AccountSummary;
import br.com.finance.transacao.application.dto.RegisterTransactionCommand;
import br.com.finance.transacao.application.dto.TransactionResponse;
import br.com.finance.transacao.domain.model.Amount;
import br.com.finance.transacao.domain.model.Currency;
import br.com.finance.transacao.domain.model.Transaction;
import br.com.finance.transacao.domain.model.TransactionType;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

public final class TransactionFixtures {

    public static final Instant NOW = Instant.parse("2026-01-15T10:00:00Z");
    public static final Clock FIXED_CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    public static final LocalDate OCCURRED_ON = LocalDate.parse("2026-01-14");
    public static final UUID USER_ID = UUID.fromString("7f1c2a4e-3b5d-4c6e-8f90-1a2b3c4d5e6f");
    public static final UUID OTHER_USER_ID = UUID.fromString("0a9b8c7d-6e5f-4a3b-9c2d-1e0f9a8b7c6d");
    public static final UUID ACCOUNT_ID = UUID.fromString("3c4d5e6f-7a8b-4c9d-8e0f-1a2b3c4d5e6f");
    public static final String DESCRIPTION = "Supermarket";

    private TransactionFixtures() {
    }

    public static Amount brl(String value) {
        return Amount.of(value, Currency.BRL);
    }

    public static Transaction anExpense() {
        return Transaction.create(
                ACCOUNT_ID, USER_ID, TransactionType.EXPENSE, brl("59.90"), DESCRIPTION, OCCURRED_ON, FIXED_CLOCK);
    }

    public static RegisterTransactionCommand aRegisterTransactionCommand() {
        return new RegisterTransactionCommand(
                USER_ID,
                ACCOUNT_ID,
                TransactionType.EXPENSE,
                new BigDecimal("59.90"),
                Currency.BRL,
                DESCRIPTION,
                OCCURRED_ON);
    }

    public static TransactionResponse aTransactionResponse() {
        return TransactionResponse.from(anExpense());
    }

    public static AccountSummary anAccountSummary() {
        return new AccountSummary(ACCOUNT_ID, USER_ID, Currency.BRL);
    }
}
