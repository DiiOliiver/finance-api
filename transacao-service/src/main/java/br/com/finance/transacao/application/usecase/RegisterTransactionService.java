package br.com.finance.transacao.application.usecase;

import br.com.finance.transacao.application.dto.AccountSummary;
import br.com.finance.transacao.application.dto.RegisterTransactionCommand;
import br.com.finance.transacao.application.dto.TransactionResponse;
import br.com.finance.transacao.application.port.in.RegisterTransactionUseCase;
import br.com.finance.transacao.application.port.out.AccountClientPort;
import br.com.finance.transacao.application.port.out.TransactionRepositoryPort;
import br.com.finance.transacao.domain.exception.AccountNotFoundException;
import br.com.finance.transacao.domain.exception.InvalidTransactionException;
import br.com.finance.transacao.domain.model.Amount;
import br.com.finance.transacao.domain.model.Transaction;
import java.time.Clock;
import java.util.Objects;

public class RegisterTransactionService implements RegisterTransactionUseCase {

    private final AccountClientPort accounts;
    private final TransactionRepositoryPort repository;
    private final Clock clock;

    public RegisterTransactionService(AccountClientPort accounts, TransactionRepositoryPort repository, Clock clock) {
        this.accounts = Objects.requireNonNull(accounts, "accounts must not be null");
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public TransactionResponse register(RegisterTransactionCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        // As regras do domínio vêm antes da chamada HTTP: um pedido inválido não gasta o conta-service.
        Amount amount = Amount.of(command.amount(), command.currency());
        Transaction transaction = Transaction.create(
                command.accountId(),
                command.userId(),
                command.type(),
                amount,
                command.description(),
                command.occurredOn(),
                clock);

        AccountSummary account = accounts.findById(command.accountId())
                .filter(found -> found.isOwnedBy(command.userId()))
                .orElseThrow(() -> new AccountNotFoundException(command.accountId()));
        if (account.currency() != transaction.currency()) {
            throw new InvalidTransactionException("Transaction currency must match account currency");
        }

        return TransactionResponse.from(repository.save(transaction));
    }
}
