package br.com.finance.conta.domain.model;

import br.com.finance.conta.domain.exception.InvalidAccountException;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Account {

    private final AccountId id;
    private final UUID userId;
    private final String name;
    private final Amount balance;
    private final Instant createdAt;

    private Account(AccountId id, UUID userId, String name, Amount balance, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.balance = Objects.requireNonNull(balance, "balance must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    // A moeda da conta é a do saldo inicial.
    public static Account create(UUID userId, String name, Amount initialBalance, Clock clock) {
        Objects.requireNonNull(initialBalance, "initialBalance must not be null");
        Objects.requireNonNull(clock, "clock must not be null");
        if (name == null || name.isBlank()) {
            throw new InvalidAccountException("Account name is required");
        }
        if (initialBalance.isNegative()) {
            throw new InvalidAccountException("Initial balance must not be negative");
        }
        return new Account(AccountId.newId(), userId, name.strip(), initialBalance, Instant.now(clock));
    }

    // Reconstrói a conta lida do banco sem reaplicar as regras de criação:
    // o saldo pode ter ficado negativo depois da abertura.
    public static Account restore(AccountId id, UUID userId, String name, Amount balance, Instant createdAt) {
        return new Account(id, userId, name, balance, createdAt);
    }

    public AccountId id() {
        return id;
    }

    public UUID userId() {
        return userId;
    }

    public String name() {
        return name;
    }

    public Amount balance() {
        return balance;
    }

    public Currency currency() {
        return balance.currency();
    }

    public Instant createdAt() {
        return createdAt;
    }

    // Identidade da entidade é o ID, não o estado.
    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof Account account && id.equals(account.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Account[id=" + id + ", currency=" + currency() + "]";
    }
}
