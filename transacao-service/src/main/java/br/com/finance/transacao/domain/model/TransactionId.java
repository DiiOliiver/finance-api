package br.com.finance.transacao.domain.model;

import java.util.Objects;
import java.util.UUID;

// O ID nasce no domínio, nunca no banco, para a entidade ser válida antes de ser salva.
public record TransactionId(UUID value) {

    public TransactionId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public static TransactionId newId() {
        return new TransactionId(UUID.randomUUID());
    }

    public static TransactionId of(UUID value) {
        return new TransactionId(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
