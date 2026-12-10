package br.com.finance.transacao.domain.model;

import br.com.finance.transacao.domain.exception.InvalidTransactionException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public final class Transaction {

    private static final int DESCRIPTION_MAX_LENGTH = 140;

    private final TransactionId id;
    private final UUID accountId;
    private final UUID userId;
    private final TransactionType type;
    private final Amount amount;
    private final String description;
    private final LocalDate occurredOn;
    private final Category category;
    private final TransactionStatus status;
    private final Instant createdAt;

    private Transaction(
            TransactionId id,
            UUID accountId,
            UUID userId,
            TransactionType type,
            Amount amount,
            String description,
            LocalDate occurredOn,
            Category category,
            TransactionStatus status,
            Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.accountId = Objects.requireNonNull(accountId, "accountId must not be null");
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.amount = Objects.requireNonNull(amount, "amount must not be null");
        this.description = Objects.requireNonNull(description, "description must not be null");
        this.occurredOn = Objects.requireNonNull(occurredOn, "occurredOn must not be null");
        this.category = Objects.requireNonNull(category, "category must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    // A transação nasce ativa e sem categoria: quem categoriza é a IA, depois do registro.
    public static Transaction create(
            UUID accountId,
            UUID userId,
            TransactionType type,
            Amount amount,
            String description,
            LocalDate occurredOn,
            Clock clock) {
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(clock, "clock must not be null");
        // O sinal vem do tipo; um valor negativo inverteria o sentido do lançamento.
        if (!amount.isPositive()) {
            throw new InvalidTransactionException("Transaction amount must be greater than zero");
        }
        if (description == null || description.isBlank()) {
            throw new InvalidTransactionException("Transaction description is required");
        }
        String normalizedDescription = description.strip();
        if (normalizedDescription.length() > DESCRIPTION_MAX_LENGTH) {
            throw new InvalidTransactionException(
                    "Transaction description must have at most " + DESCRIPTION_MAX_LENGTH + " characters");
        }
        return new Transaction(
                TransactionId.newId(),
                accountId,
                userId,
                type,
                amount,
                normalizedDescription,
                occurredOn,
                Category.UNCLASSIFIED,
                TransactionStatus.ACTIVE,
                Instant.now(clock));
    }

    // Reconstrói a transação lida do banco sem reaplicar as regras de criação.
    public static Transaction restore(
            TransactionId id,
            UUID accountId,
            UUID userId,
            TransactionType type,
            Amount amount,
            String description,
            LocalDate occurredOn,
            Category category,
            TransactionStatus status,
            Instant createdAt) {
        return new Transaction(
                id, accountId, userId, type, amount, description, occurredOn, category, status, createdAt);
    }

    public boolean isReversed() {
        return status == TransactionStatus.REVERSED;
    }

    public TransactionId id() {
        return id;
    }

    public UUID accountId() {
        return accountId;
    }

    public UUID userId() {
        return userId;
    }

    public TransactionType type() {
        return type;
    }

    public Amount amount() {
        return amount;
    }

    public Currency currency() {
        return amount.currency();
    }

    public String description() {
        return description;
    }

    public LocalDate occurredOn() {
        return occurredOn;
    }

    public Category category() {
        return category;
    }

    public TransactionStatus status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
