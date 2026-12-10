package br.com.finance.transacao.infra.web.request;

import br.com.finance.transacao.domain.model.Currency;
import br.com.finance.transacao.domain.model.TransactionType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

// O userId não vem no corpo: chega no header X-User-Id, preenchido pelo gateway.
public record RegisterTransactionRequest(
        @NotNull UUID accountId,
        @NotNull TransactionType type,
        // Mais de duas casas é recusado aqui, em vez de arredondado em silêncio pelo Amount.
        @NotNull @Positive @Digits(integer = 15, fraction = 2) BigDecimal amount,
        @NotNull Currency currency,
        @NotBlank @Size(max = 140) String description,
        @NotNull LocalDate occurredOn) {
}
