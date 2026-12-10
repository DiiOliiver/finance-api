package br.com.finance.transacao.domain.model;

// O valor da transação é sempre positivo; é o tipo que diz se ele entra ou sai da conta.
public enum TransactionType {
    INCOME,
    EXPENSE
}
