package br.com.finance.transacao.infra.persistence.mongo;

import br.com.finance.transacao.application.port.out.TransactionRepositoryPort;
import br.com.finance.transacao.domain.model.Transaction;
import br.com.finance.transacao.infra.persistence.mongo.mapper.TransactionDocumentMapper;
import org.springframework.stereotype.Component;

@Component
class TransactionRepositoryAdapter implements TransactionRepositoryPort {

    private final TransactionMongoRepository repository;
    private final TransactionDocumentMapper mapper;

    TransactionRepositoryAdapter(TransactionMongoRepository repository, TransactionDocumentMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Transaction save(Transaction transaction) {
        TransactionDocument saved = repository.save(mapper.toDocument(transaction));
        return mapper.toDomain(saved);
    }
}
