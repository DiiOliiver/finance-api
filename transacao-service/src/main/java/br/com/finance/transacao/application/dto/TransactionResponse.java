package br.com.finance.transacao.application.dto;

import br.com.finance.transacao.domain.model.Category;
import br.com.finance.transacao.domain.model.Currency;
import br.com.finance.transacao.domain.model.Transaction;
import br.com.finance.transacao.domain.model.TransactionStatus;
import br.com.finance.transacao.domain.model.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

// Visão de leitura da transação: a entidade não sai da camada application.
public record TransactionResponse(
        UUID id,
        UUID accountId,
        UUID userId,
        TransactionType type,
        BigDecimal amount,
        Currency currency,
        String description,
        LocalDate occurredOn,
        Category category,
        TransactionStatus status,
        Instant createdAt) {

    public static TransactionResponse from(Transaction transaction) {
        return new TransactionResponse(
                transaction.id().value(),
                transaction.accountId(),
                transaction.userId(),
                transaction.type(),
                transaction.amount().value(),
                transaction.currency(),
                transaction.description(),
                transaction.occurredOn(),
                transaction.category(),
                transaction.status(),
                transaction.createdAt());
    }
}
