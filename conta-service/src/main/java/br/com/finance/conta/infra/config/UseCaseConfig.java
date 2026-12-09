package br.com.finance.conta.infra.config;

import br.com.finance.conta.application.port.in.CreateAccountUseCase;
import br.com.finance.conta.application.port.in.GetAccountUseCase;
import br.com.finance.conta.application.port.out.AccountRepositoryPort;
import br.com.finance.conta.application.usecase.CreateAccountService;
import br.com.finance.conta.application.usecase.GetAccountService;
import java.time.Clock;
import java.time.ZoneOffset;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Os casos de uso são Java puro; é aqui que a infra os registra no Spring.
@Configuration
class UseCaseConfig {

    // Precisão de milissegundos, a mesma que o Mongo guarda: o POST e o GET devolvem o mesmo createdAt.
    @Bean
    Clock clock() {
        return Clock.tickMillis(ZoneOffset.UTC);
    }

    @Bean
    CreateAccountUseCase createAccountUseCase(AccountRepositoryPort repository, Clock clock) {
        return new CreateAccountService(repository, clock);
    }

    @Bean
    GetAccountUseCase getAccountUseCase(AccountRepositoryPort repository) {
        return new GetAccountService(repository);
    }
}
