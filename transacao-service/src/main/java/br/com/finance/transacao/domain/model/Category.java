package br.com.finance.transacao.domain.model;

// Lista fechada usada pela IA na categorização; resposta fora dela vira UNCLASSIFIED.
public enum Category {
    FOOD,
    HOUSING,
    TRANSPORT,
    HEALTH,
    EDUCATION,
    LEISURE,
    SHOPPING,
    BILLS,
    SALARY,
    INVESTMENTS,
    OTHER,
    UNCLASSIFIED
}
