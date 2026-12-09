package br.com.finance.conta.domain.model;

import java.util.Objects;
import java.util.UUID;

// O ID nasce no domínio, nunca no banco, para a entidade ser válida antes de ser salva.
public record AccountId(UUID value) {

    public AccountId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public static AccountId newId() {
        return new AccountId(UUID.randomUUID());
    }

    public static AccountId of(UUID value) {
        return new AccountId(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
