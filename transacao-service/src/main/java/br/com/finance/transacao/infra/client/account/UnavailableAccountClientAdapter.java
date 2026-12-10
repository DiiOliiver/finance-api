package br.com.finance.transacao.infra.client.account;

import br.com.finance.commons.exception.ServiceUnavailableException;
import br.com.finance.transacao.application.dto.AccountSummary;
import br.com.finance.transacao.application.port.out.AccountClientPort;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

// Provisório até a E3·T3, que traz o AccountClientAdapter (HTTP com circuit breaker) e apaga esta
// classe. Responde como o fallback do circuito aberto: o serviço sobe e o POST devolve 503, sem
// aceitar transação para uma conta que não foi conferida.
@Component
class UnavailableAccountClientAdapter implements AccountClientPort {

    static final String MESSAGE = "conta-service is unavailable";

    @Override
    public Optional<AccountSummary> findById(UUID accountId) {
        throw new ServiceUnavailableException(MESSAGE);
    }
}
