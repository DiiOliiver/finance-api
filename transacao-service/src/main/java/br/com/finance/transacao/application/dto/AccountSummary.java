package br.com.finance.transacao.application.dto;

import br.com.finance.transacao.domain.model.Currency;
import java.util.Objects;
import java.util.UUID;

// Só o que o transacao-service precisa saber da conta, sem copiar o modelo do conta-service.
public record AccountSummary(UUID id, UUID userId, Currency currency) {

    public AccountSummary {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(currency, "currency must not be null");
    }

    public boolean isOwnedBy(UUID candidateUserId) {
        return userId.equals(candidateUserId);
    }
}
