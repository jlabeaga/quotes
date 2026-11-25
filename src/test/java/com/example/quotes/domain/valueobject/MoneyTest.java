package com.example.quotes.domain.valueobject;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoneyTest {

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount));
    }

    @Test
    void zero_hasZeroAmount() {
        assertEquals(0, Money.ZERO.getAmount().compareTo(BigDecimal.ZERO));
    }

    @Test
    void isGreaterThanZero_isTrue_whenAmountIsPositive() {
        assertTrue(money("0.01").isGreaterThanZero());
    }

    @Test
    void isGreaterThanZero_isFalse_whenAmountIsZero() {
        assertFalse(Money.ZERO.isGreaterThanZero());
    }

    @Test
    void isGreaterThanZero_isFalse_whenAmountIsNegative() {
        assertFalse(money("-1.00").isGreaterThanZero());
    }

    @Test
    void constructor_throwsNullPointerException_whenAmountIsNull() {
        assertThrows(NullPointerException.class, () -> new Money(null));
    }

    @Test
    void constructor_normalizesScaleToTwoDecimals() {
        assertEquals(2, money("5").getAmount().scale());
        assertEquals(2, money("5.123456").getAmount().scale());
        assertEquals(new BigDecimal("5.12"), money("5.123456").getAmount());
    }

    @Test
    void isGreaterThan_isTrue_whenAmountIsHigher() {
        assertTrue(money("10.00").isGreaterThan(money("9.99")));
    }

    @Test
    void isGreaterThan_isFalse_whenAmountIsEqualOrLower() {
        assertFalse(money("10.00").isGreaterThan(money("10.00")));
        assertFalse(money("9.99").isGreaterThan(money("10.00")));
    }

    @Test
    void isGreaterThan_ignoresScaleDifferences() {
        assertFalse(money("10").isGreaterThan(money("10.00")));
    }

    @Test
    void isGreaterThan_throwsNullPointerException_whenOtherIsNull() {
        assertThrows(NullPointerException.class, () -> money("1.00").isGreaterThan(null));
    }

    @Test
    void add_sumsAmounts() {
        assertEquals(money("30.50"), money("10.25").add(money("20.25")));
    }

    @Test
    void add_roundsToTwoDecimalsHalfEven() {
        assertEquals(money("0.12"), money("0.115").add(Money.ZERO));
        assertEquals(money("0.12"), money("0.125").add(Money.ZERO));
        assertEquals(money("0.14"), money("0.135").add(Money.ZERO));
    }

    @Test
    void add_returnsNewInstanceAndLeavesOperandsUnchanged() {
        Money a = money("1.00");
        Money b = money("2.00");
        a.add(b);
        assertEquals(money("1.00"), a);
        assertEquals(money("2.00"), b);
    }

    @Test
    void subtract_subtractsAmounts() {
        assertEquals(money("4.50"), money("10.00").subtract(money("5.50")));
    }

    @Test
    void subtract_canProduceNegativeAmount() {
        assertEquals(money("-5.00"), money("5.00").subtract(money("10.00")));
    }

    @Test
    void multiply_multipliesAmountByInteger() {
        assertEquals(money("30.00"), money("7.50").multiply(4));
    }

    @Test
    void multiply_byZeroGivesZero() {
        assertEquals(money("0.00"), money("7.50").multiply(0));
    }

    @Test
    void multiply_roundsToTwoDecimals() {
        assertEquals(money("0.30"), money("0.101").multiply(3));
    }

    @Test
    void add_throwsNullPointerException_whenOtherIsNull() {
        assertThrows(NullPointerException.class, () -> money("1.00").add(null));
    }

    @Test
    void equals_isTrue_forSameAmountAndScale() {
        assertEquals(money("5.00"), money("5.00"));
        assertEquals(money("5.00").hashCode(), money("5.00").hashCode());
    }

    @Test
    void equals_isFalse_forDifferentAmounts() {
        assertNotEquals(money("5.00"), money("5.01"));
    }

    @Test
    void equals_isFalse_forNullAndOtherTypes() {
        assertNotEquals(null, money("5.00"));
        assertNotEquals("5.00", money("5.00"));
    }

    @Test
    void equals_ignoresInputScale() {
        assertEquals(money("5"), money("5.00"));
        assertEquals(money("5").hashCode(), money("5.00").hashCode());
        assertEquals(Money.ZERO, money("0.000"));
    }
}
