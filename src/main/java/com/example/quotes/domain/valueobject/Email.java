package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.exception.InvalidEmailException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * An email address. The value is trimmed and normalized to lower case.
 *
 * @throws InvalidEmailException if the address is null or not a valid email address
 */
public record Email(String value) {

    private static final int MAX_LENGTH = 254;

    private static final Pattern PATTERN = Pattern.compile(
            "^[a-z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?)+$");

    public Email {
        if (value == null) {
            throw new InvalidEmailException("Email must not be null");
        }
        value = value.trim().toLowerCase(Locale.ROOT);
        if (value.length() > MAX_LENGTH || !PATTERN.matcher(value).matches() || hasInvalidLocalPart(value)) {
            throw new InvalidEmailException("Invalid email address: '" + value + "'");
        }
    }

    private static boolean hasInvalidLocalPart(String value) {
        String local = value.substring(0, value.indexOf('@'));
        return local.length() > 64 || local.startsWith(".") || local.endsWith(".") || local.contains("..");
    }

    /**
     * The part before the '@'.
     */
    public String localPart() {
        return value.substring(0, value.indexOf('@'));
    }

    /**
     * The part after the '@'.
     */
    public String domain() {
        return value.substring(value.indexOf('@') + 1);
    }

    public static Email of(String value) {
        return new Email(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
