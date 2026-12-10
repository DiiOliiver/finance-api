package br.com.finance.transacao.application.port.out;

import br.com.finance.transacao.application.dto.AccountSummary;
import java.util.Optional;
import java.util.UUID;

/**
 * Consulta de contas no conta-service. A implementação fica na infra (HTTP com circuit breaker), e
 * quando o serviço estiver indisponível ela lança a exceção de serviço indisponível (HTTP 503).
 */
public interface AccountClientPort {

    /** Busca a conta pelo ID; vazio quando ela não existe. */
    Optional<AccountSummary> findById(UUID accountId);
}
