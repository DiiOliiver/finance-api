package br.com.finance.conta.infra.persistence.mongo.mapper;

import br.com.finance.conta.domain.model.Account;
import br.com.finance.conta.domain.model.AccountId;
import br.com.finance.conta.domain.model.Amount;
import br.com.finance.conta.domain.model.Currency;
import br.com.finance.conta.infra.persistence.mongo.AccountDocument;
import org.springframework.stereotype.Component;

@Component
public class AccountDocumentMapper {

    public AccountDocument toDocument(Account account) {
        return new AccountDocument(
                account.id().value(),
                account.userId(),
                account.name(),
                account.balance().value(),
                account.currency().name(),
                account.createdAt());
    }

    // Usa restore, e não create: o que está no banco já passou pelas regras de criação.
    public Account toDomain(AccountDocument document) {
        return Account.restore(
                AccountId.of(document.id()),
                document.userId(),
                document.name(),
                Amount.of(document.balance(), Currency.valueOf(document.currency())),
                document.createdAt());
    }
}
