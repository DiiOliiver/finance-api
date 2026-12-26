package br.com.finance.commons.exception;

import java.time.Duration;
import java.util.Objects;

// Uma dependência externa (outro serviço, RustFS, API do Claude) não respondeu ou está com o
// circuito aberto; o ProblemDetailsHandler responde 503 com o header Retry-After.
// Não estende BusinessException: indica falha do destino, então deve contar para abrir o circuito.
public class ServiceUnavailableException extends RuntimeException {

    // Sugestão ao cliente de quando tentar de novo, próxima da espera do circuito aberto.
    public static final Duration DEFAULT_RETRY_AFTER = Duration.ofSeconds(30);

    private final Duration retryAfter;

    public ServiceUnavailableException(String message) {
        this(message, DEFAULT_RETRY_AFTER, null);
    }

    public ServiceUnavailableException(String message, Throwable cause) {
        this(message, DEFAULT_RETRY_AFTER, cause);
    }

    public ServiceUnavailableException(String message, Duration retryAfter, Throwable cause) {
        super(message, cause);
        this.retryAfter = Objects.requireNonNull(retryAfter, "retryAfter must not be null");
    }

    public Duration retryAfter() {
        return retryAfter;
    }
}
