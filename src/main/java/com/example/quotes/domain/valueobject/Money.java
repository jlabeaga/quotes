package com.example.quotes.domain.valueobject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * An immutable amount of money. The amount is never null and is always
 * normalized to two decimals (half-even), so equal amounts are always {@link #equals equal}
 * regardless of the scale they were created with.
 */
public class Money {
    private static final int SCALE = 2;

    private final BigDecimal amount;

    public static final Money ZERO = new Money(BigDecimal.ZERO);

    public Money(BigDecimal amount) {
        Objects.requireNonNull(amount, "Money amount must not be null");
        this.amount = amount.setScale(SCALE, RoundingMode.HALF_EVEN);
    }

    public boolean isGreaterThanZero() {
        return this.amount.signum() > 0;
    }

    public boolean isGreaterThan(Money money) {
        return this.amount.compareTo(money.getAmount()) > 0;
    }

    public Money add(Money money) {
        return new Money(this.amount.add(money.getAmount()));
    }

    public Money subtract(Money money) {
        return new Money(this.amount.subtract(money.getAmount()));
    }

    public Money multiply(int multiplier) {
        return new Money(this.amount.multiply(new BigDecimal(multiplier)));
    }

    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        return amount.equals(money.amount);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount);
    }
}
