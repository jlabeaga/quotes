package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.exception.InvalidLanguageException;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LanguageTest {

    @Test
    void of_createsLanguage_whenCodeIsValid() {
        assertEquals("es", Language.of("es").code());
    }

    @Test
    void of_normalizesCodeToLowerCase() {
        assertEquals(Language.of("en"), Language.of(" EN "));
    }

    @Test
    void name_returnsEnglishDisplayName() {
        assertEquals("Spanish", Language.of("es").name());
        assertEquals("English", Language.of("EN").name());
    }

    @Test
    void of_throwsInvalidLanguageException_whenCodeIsNull() {
        assertThrows(InvalidLanguageException.class, () -> Language.of(null));
    }

    @Test
    void of_throwsInvalidLanguageException_whenCodeIsNotAnIsoCode() {
        assertThrows(InvalidLanguageException.class, () -> Language.of("xx"));
        assertThrows(InvalidLanguageException.class, () -> Language.of("spa"));
        assertThrows(InvalidLanguageException.class, () -> Language.of(""));
    }

    @Test
    void equals_isBasedOnCode() {
        assertEquals(Language.of("fr"), Language.of("fr"));
    }
}
