package br.com.finance.conta.support.fixtures;

import br.com.finance.conta.application.dto.AccountResponse;
import br.com.finance.conta.application.dto.CreateAccountCommand;
import br.com.finance.conta.domain.model.Account;
import br.com.finance.conta.domain.model.Amount;
import br.com.finance.conta.domain.model.Currency;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

public final class AccountFixtures {

    public static final Instant NOW = Instant.parse("2026-01-15T10:00:00Z");
    public static final Clock FIXED_CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    public static final UUID USER_ID = UUID.fromString("7f1c2a4e-3b5d-4c6e-8f90-1a2b3c4d5e6f");
    public static final String NAME = "Checking account";

    private AccountFixtures() {
    }

    public static Amount brl(String value) {
        return Amount.of(value, Currency.BRL);
    }

    public static CreateAccountCommand aCreateAccountCommand() {
        return new CreateAccountCommand(USER_ID, NAME, new BigDecimal("100.00"), Currency.BRL);
    }

    public static Account anAccount() {
        return Account.create(USER_ID, NAME, brl("100.00"), FIXED_CLOCK);
    }

    public static AccountResponse anAccountResponse() {
        return AccountResponse.from(anAccount());
    }
}
