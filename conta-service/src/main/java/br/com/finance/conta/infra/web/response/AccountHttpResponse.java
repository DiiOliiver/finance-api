package br.com.finance.conta.infra.web.response;

import br.com.finance.conta.domain.model.Currency;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AccountHttpResponse(UUID id, String name, BigDecimal balance, Currency currency, Instant createdAt) {
}
