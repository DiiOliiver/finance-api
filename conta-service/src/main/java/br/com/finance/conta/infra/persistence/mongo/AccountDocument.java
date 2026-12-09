package br.com.finance.conta.infra.persistence.mongo;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

// Forma da conta no Mongo; a regra de negócio continua só no Account do domínio.
// Sem @Version por enquanto: o saldo só passa a ser alterado na E5, quando entra o lock otimista.
@Document("accounts")
public record AccountDocument(
        @Id UUID id,
        UUID userId,
        String name,
        @Field(targetType = FieldType.DECIMAL128) BigDecimal balance,
        String currency,
        Instant createdAt) {
}
