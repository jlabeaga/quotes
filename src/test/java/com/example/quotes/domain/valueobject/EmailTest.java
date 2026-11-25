package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.exception.InvalidEmailException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmailTest {

    @Test
    void of_createsEmail_whenAddressIsValid() {
        assertEquals("john.doe@example.com", Email.of("john.doe@example.com").value());
        assertEquals("a+tag@sub.example.co.uk", Email.of("a+tag@sub.example.co.uk").value());
    }

    @Test
    void of_trimsAndNormalizesToLowerCase() {
        assertEquals(Email.of("john@example.com"), Email.of("  John@Example.COM "));
    }

    @Test
    void localPartAndDomain_areExtracted() {
        Email email = Email.of("john.doe@example.com");
        assertEquals("john.doe", email.localPart());
        assertEquals("example.com", email.domain());
    }

    @Test
    void toString_returnsAddress() {
        assertEquals("john@example.com", Email.of("john@example.com").toString());
    }

    @Test
    void of_throwsInvalidEmailException_whenNull() {
        assertThrows(InvalidEmailException.class, () -> Email.of(null));
    }

    @Test
    void of_throwsInvalidEmailException_whenMalformed() {
        assertThrows(InvalidEmailException.class, () -> Email.of(""));
        assertThrows(InvalidEmailException.class, () -> Email.of("   "));
        assertThrows(InvalidEmailException.class, () -> Email.of("john"));
        assertThrows(InvalidEmailException.class, () -> Email.of("john@"));
        assertThrows(InvalidEmailException.class, () -> Email.of("@example.com"));
        assertThrows(InvalidEmailException.class, () -> Email.of("john@example"));
        assertThrows(InvalidEmailException.class, () -> Email.of("john@@example.com"));
        assertThrows(InvalidEmailException.class, () -> Email.of("john doe@example.com"));
        assertThrows(InvalidEmailException.class, () -> Email.of(".john@example.com"));
        assertThrows(InvalidEmailException.class, () -> Email.of("john.@example.com"));
        assertThrows(InvalidEmailException.class, () -> Email.of("jo..hn@example.com"));
        assertThrows(InvalidEmailException.class, () -> Email.of("john@-example.com"));
        assertThrows(InvalidEmailException.class, () -> Email.of("john@example..com"));
    }

    @Test
    void of_throwsInvalidEmailException_whenTooLong() {
        String longLocal = "a".repeat(65) + "@example.com";
        assertThrows(InvalidEmailException.class, () -> Email.of(longLocal));
    }

    @Test
    void equals_isBasedOnValue() {
        assertEquals(Email.of("a@example.com"), Email.of("A@example.com"));
    }
}
