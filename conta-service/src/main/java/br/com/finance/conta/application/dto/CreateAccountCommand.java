package br.com.finance.conta.application.dto;

import br.com.finance.conta.domain.model.Currency;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateAccountCommand(UUID userId, String name, BigDecimal initialBalance, Currency currency) {
}
