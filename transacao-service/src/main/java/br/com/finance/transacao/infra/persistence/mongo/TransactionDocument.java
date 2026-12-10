package br.com.finance.transacao.infra.persistence.mongo;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

// Forma da transação no Mongo; a regra de negócio continua só no Transaction do domínio.
// Enums gravados como String, nunca pelo ordinal.
@Document("transactions")
public record TransactionDocument(
        @Id UUID id,
        UUID accountId,
        UUID userId,
        String type,
        @Field(targetType = FieldType.DECIMAL128) BigDecimal amount,
        String currency,
        String description,
        LocalDate occurredOn,
        String category,
        String status,
        Instant createdAt) {
}
