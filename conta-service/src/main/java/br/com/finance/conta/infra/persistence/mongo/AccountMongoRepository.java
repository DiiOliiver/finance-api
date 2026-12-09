package br.com.finance.conta.infra.persistence.mongo;

import java.util.UUID;
import org.springframework.data.mongodb.repository.MongoRepository;

// Package-private: só o AccountRepositoryAdapter fala com o Spring Data.
interface AccountMongoRepository extends MongoRepository<AccountDocument, UUID> {
}
