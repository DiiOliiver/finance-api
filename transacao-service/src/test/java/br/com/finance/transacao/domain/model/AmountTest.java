package br.com.finance.transacao.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AmountTest {

    @ParameterizedTest
    @CsvSource({"10, 10.00", "10.0, 10.00", "10.005, 10.00", "10.015, 10.02", "-3.5, -3.50"})
    void shouldNormalizeScaleToTwoWithHalfEven(String input, String expected) {
        // quando
        Amount amount = Amount.of(input, Currency.BRL);

        // então
        assertThat(amount.value()).isEqualTo(new BigDecimal(expected));
    }

    @Test
    void shouldBeEqualRegardlessOfOriginalScale() {
        // então
        assertThat(Amount.of("10.0", Currency.USD)).isEqualTo(Amount.of(new BigDecimal("10.00"), Currency.USD));
    }

    @Test
    void shouldNotBeEqualWhenCurrencyDiffers() {
        // então
        assertThat(Amount.of("10.00", Currency.BRL)).isNotEqualTo(Amount.of("10.00", Currency.EUR));
    }

    @ParameterizedTest
    @CsvSource({"-0.01, false", "0.00, false", "0.004, false", "0.01, true"})
    void shouldTellWhenPositive(String value, boolean positive) {
        // então
        assertThat(Amount.of(value, Currency.BRL).isPositive()).isEqualTo(positive);
    }

    @Test
    void shouldRejectNullValue() {
        // então
        assertThatNullPointerException().isThrownBy(() -> Amount.of((String) null, Currency.BRL));
        assertThatNullPointerException().isThrownBy(() -> Amount.of((BigDecimal) null, Currency.BRL));
    }

    @Test
    void shouldRejectNullCurrency() {
        // então
        assertThatNullPointerException().isThrownBy(() -> Amount.of("1.00", null));
    }
}
