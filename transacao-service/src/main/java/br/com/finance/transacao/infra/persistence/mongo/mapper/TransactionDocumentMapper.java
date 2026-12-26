package br.com.finance.transacao.infra.persistence.mongo.mapper;

import br.com.finance.transacao.domain.model.Amount;
import br.com.finance.transacao.domain.model.Category;
import br.com.finance.transacao.domain.model.Currency;
import br.com.finance.transacao.domain.model.Transaction;
import br.com.finance.transacao.domain.model.TransactionId;
import br.com.finance.transacao.domain.model.TransactionStatus;
import br.com.finance.transacao.domain.model.TransactionType;
import br.com.finance.transacao.infra.persistence.mongo.TransactionDocument;
import org.springframework.stereotype.Component;

@Component
public class TransactionDocumentMapper {

    public TransactionDocument toDocument(Transaction transaction) {
        return new TransactionDocument(
                transaction.id().value(),
                transaction.accountId(),
                transaction.userId(),
                transaction.type().name(),
                transaction.amount().value(),
                transaction.currency().name(),
                transaction.description(),
                transaction.occurredOn(),
                transaction.category().name(),
                transaction.status().name(),
                transaction.createdAt());
    }

    // Usa restore, e não create: o que está no banco já passou pelas regras de criação.
    public Transaction toDomain(TransactionDocument document) {
        return Transaction.restore(
                TransactionId.of(document.id()),
                document.accountId(),
                document.userId(),
                TransactionType.valueOf(document.type()),
                Amount.of(document.amount(), Currency.valueOf(document.currency())),
                document.description(),
                document.occurredOn(),
                Category.valueOf(document.category()),
                TransactionStatus.valueOf(document.status()),
                document.createdAt());
    }
}
