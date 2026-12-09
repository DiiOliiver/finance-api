package br.com.finance.commons.exception;

/**
 * Base das exceções de negócio de todos os serviços.
 *
 * <p>É Java puro para poder ser estendida pelo {@code domain} sem trazer dependências de
 * framework. Fica em {@code ignore-exceptions} do Resilience4j: um erro de regra (ex.: 404 ou
 * 422 de outro serviço) não indica falha do destino e não deve abrir o circuito.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
