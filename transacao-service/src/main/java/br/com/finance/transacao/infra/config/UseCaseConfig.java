package br.com.finance.transacao.infra.config;

import br.com.finance.transacao.application.port.in.RegisterTransactionUseCase;
import br.com.finance.transacao.application.port.out.AccountClientPort;
import br.com.finance.transacao.application.port.out.TransactionRepositoryPort;
import br.com.finance.transacao.application.usecase.RegisterTransactionService;
import java.time.Clock;
import java.time.ZoneOffset;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Os casos de uso são Java puro; é aqui que a infra os registra no Spring.
@Configuration
class UseCaseConfig {

    // Precisão de milissegundos, a mesma que o Mongo guarda: a resposta do POST e a leitura do banco batem.
    @Bean
    Clock clock() {
        return Clock.tickMillis(ZoneOffset.UTC);
    }

    @Bean
    RegisterTransactionUseCase registerTransactionUseCase(
            AccountClientPort accounts, TransactionRepositoryPort repository, Clock clock) {
        return new RegisterTransactionService(accounts, repository, clock);
    }
}
