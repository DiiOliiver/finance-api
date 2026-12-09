package br.com.finance.conta.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Amount(BigDecimal value, Currency currency) {

    private static final int SCALE = 2;

    public Amount {
        Objects.requireNonNull(value, "value must not be null");
        Objects.requireNonNull(currency, "currency must not be null");
        // Escala sempre 2: assim o equals do record não diferencia 10.0 de 10.00.
        value = value.setScale(SCALE, RoundingMode.HALF_EVEN);
    }

    public static Amount of(BigDecimal value, Currency currency) {
        return new Amount(value, currency);
    }

    public static Amount of(String value, Currency currency) {
        Objects.requireNonNull(value, "value must not be null");
        return new Amount(new BigDecimal(value), currency);
    }

    public static Amount zero(Currency currency) {
        return new Amount(BigDecimal.ZERO, currency);
    }

    public boolean isNegative() {
        return value.signum() < 0;
    }

    public boolean isZero() {
        return value.signum() == 0;
    }
}
