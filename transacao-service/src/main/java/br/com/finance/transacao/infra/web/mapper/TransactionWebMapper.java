package br.com.finance.transacao.infra.web.mapper;

import br.com.finance.transacao.application.dto.RegisterTransactionCommand;
import br.com.finance.transacao.application.dto.TransactionResponse;
import br.com.finance.transacao.infra.web.request.RegisterTransactionRequest;
import br.com.finance.transacao.infra.web.response.TransactionHttpResponse;
import java.util.UUID;

// Tradução entre o contrato HTTP e os DTOs dos casos de uso; sem regra de negócio.
public final class TransactionWebMapper {

    private TransactionWebMapper() {
    }

    public static RegisterTransactionCommand toCommand(UUID userId, RegisterTransactionRequest request) {
        return new RegisterTransactionCommand(
                userId,
                request.accountId(),
                request.type(),
                request.amount(),
                request.currency(),
                request.description(),
                request.occurredOn());
    }

    public static TransactionHttpResponse toHttpResponse(TransactionResponse transaction) {
        return new TransactionHttpResponse(
                transaction.id(),
                transaction.accountId(),
                transaction.type(),
                transaction.amount(),
                transaction.currency(),
                transaction.description(),
                transaction.occurredOn(),
                transaction.category(),
                transaction.status(),
                transaction.createdAt());
    }
}
