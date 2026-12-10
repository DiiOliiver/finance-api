package br.com.finance.transacao.application.dto;

import br.com.finance.transacao.domain.model.Currency;
import br.com.finance.transacao.domain.model.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record RegisterTransactionCommand(
        UUID userId,
        UUID accountId,
        TransactionType type,
        BigDecimal amount,
        Currency currency,
        String description,
        LocalDate occurredOn) {
}
