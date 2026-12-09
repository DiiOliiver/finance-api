package br.com.finance.conta.domain.model;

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
        // dado
        Amount withOneDecimal = Amount.of("10.0", Currency.USD);
        Amount withTwoDecimals = Amount.of(new BigDecimal("10.00"), Currency.USD);

        // então
        assertThat(withOneDecimal).isEqualTo(withTwoDecimals);
    }

    @Test
    void shouldNotBeEqualWhenCurrencyDiffers() {
        // então
        assertThat(Amount.of("10.00", Currency.BRL)).isNotEqualTo(Amount.of("10.00", Currency.EUR));
    }

    @Test
    void shouldCreateZero() {
        // quando
        Amount zero = Amount.zero(Currency.EUR);

        // então
        assertThat(zero.isZero()).isTrue();
        assertThat(zero.isNegative()).isFalse();
        assertThat(zero.currency()).isEqualTo(Currency.EUR);
    }

    @ParameterizedTest
    @CsvSource({"-0.01, true", "0.00, false", "0.01, false"})
    void shouldTellWhenNegative(String value, boolean negative) {
        // então
        assertThat(Amount.of(value, Currency.BRL).isNegative()).isEqualTo(negative);
    }

    @Test
    void shouldRejectNullValue() {
        // então
        assertThatNullPointerException().isThrownBy(() -> Amount.of((BigDecimal) null, Currency.BRL));
    }

    @Test
    void shouldRejectNullCurrency() {
        // então
        assertThatNullPointerException().isThrownBy(() -> Amount.of("1.00", null));
    }
}
