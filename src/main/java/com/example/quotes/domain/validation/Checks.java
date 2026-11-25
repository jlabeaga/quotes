package com.example.quotes.domain.validation;

import com.example.quotes.domain.valueobject.BaseId;
import com.example.quotes.domain.valueobject.Money;

import java.time.LocalDate;
import java.util.function.Function;

/**
 * Reusable domain invariant checks. Each instance throws the domain exception
 * of the object that owns it, so every entity keeps its own exception type:
 *
 * <pre>{@code
 * private static final Checks<InvalidCourseException> CHECK = Checks.throwing(InvalidCourseException::new);
 * }</pre>
 *
 * All checks return the validated value, so they can be used inline in constructors,
 * including inside the {@code super(...)} call.
 */
public final class Checks<E extends RuntimeException> {

    private final Function<String, E> exceptionFactory;

    private Checks(Function<String, E> exceptionFactory) {
        this.exceptionFactory = exceptionFactory;
    }

    public static <E extends RuntimeException> Checks<E> throwing(Function<String, E> exceptionFactory) {
        return new Checks<>(exceptionFactory);
    }

    /**
     * The value must not be null.
     */
    public <T> T required(T value, String fieldName) {
        if (value == null) {
            throw exceptionFactory.apply(fieldName + " must not be empty");
        }
        return value;
    }

    /**
     * The text must not be null or blank.
     */
    public String requiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw exceptionFactory.apply(fieldName + " must not be empty");
        }
        return value;
    }

    /**
     * The id must not be null and its value must not be null or blank.
     */
    public <I extends BaseId<String>> I requiredId(I id, String fieldName) {
        if (id == null || id.getValue() == null || id.getValue().isBlank()) {
            throw exceptionFactory.apply(fieldName + " must not be empty");
        }
        return id;
    }

    /**
     * The money amount must not be null or negative (zero is allowed).
     */
    public Money requiredNonNegative(Money value, String fieldName) {
        required(value, fieldName);
        if (value.getAmount().signum() < 0) {
            throw exceptionFactory.apply(fieldName + " must not be negative");
        }
        return value;
    }

    /**
     * Both dates must not be null and the end date must not be before the start date
     * (the same day is allowed).
     */
    public void requiredDateRange(LocalDate startDate, LocalDate endDate, String objectName) {
        required(startDate, objectName + " start date");
        required(endDate, objectName + " end date");
        if (endDate.isBefore(startDate)) {
            throw exceptionFactory.apply(
                    objectName + " end date (" + endDate + ") must not be before start date (" + startDate + ")");
        }
    }
}
