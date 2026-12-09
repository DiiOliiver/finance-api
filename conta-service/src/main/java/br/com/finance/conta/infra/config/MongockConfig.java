package br.com.finance.conta.infra.config;

import io.mongock.runner.springboot.EnableMongock;
import org.springframework.context.annotation.Configuration;

// Os ChangeUnits rodam na subida do serviço, antes de ele aceitar requisições.
@Configuration
@EnableMongock
class MongockConfig {
}
