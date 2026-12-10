package br.com.finance.transacao.domain.model;

// Transações não são apagadas: o estorno só muda o status para REVERSED.
public enum TransactionStatus {
    ACTIVE,
    REVERSED
}
