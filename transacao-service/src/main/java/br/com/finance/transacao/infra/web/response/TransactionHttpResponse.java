package br.com.finance.transacao.infra.web.response;

import br.com.finance.transacao.domain.model.Category;
import br.com.finance.transacao.domain.model.Currency;
import br.com.finance.transacao.domain.model.TransactionStatus;
import br.com.finance.transacao.domain.model.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionHttpResponse(
        UUID id,
        UUID accountId,
        TransactionType type,
        BigDecimal amount,
        Currency currency,
        String description,
        LocalDate occurredOn,
        Category category,
        TransactionStatus status,
        Instant createdAt) {
}
