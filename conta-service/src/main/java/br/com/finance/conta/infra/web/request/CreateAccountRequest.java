package br.com.finance.conta.infra.web.request;

import br.com.finance.conta.domain.model.Currency;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

// O userId não vem no corpo: chega no header X-User-Id, preenchido pelo gateway.
public record CreateAccountRequest(
        @NotBlank @Size(max = 100) String name,
        // Mais de duas casas é recusado aqui, em vez de arredondado em silêncio pelo Amount.
        @NotNull @PositiveOrZero @Digits(integer = 15, fraction = 2) BigDecimal initialBalance,
        @NotNull Currency currency) {
}
