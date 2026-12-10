package br.com.finance.transacao.infra.persistence.mongo;

import java.util.UUID;
import org.springframework.data.mongodb.repository.MongoRepository;

// Package-private: só o TransactionRepositoryAdapter fala com o Spring Data.
interface TransactionMongoRepository extends MongoRepository<TransactionDocument, UUID> {
}
