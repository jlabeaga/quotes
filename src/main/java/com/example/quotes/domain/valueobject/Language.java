package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.exception.InvalidLanguageException;

import java.util.Locale;
import java.util.Set;

/**
 * A language, identified by its ISO 639-1 two-letter code (e.g. "es", "en").
 * The code is normalized to lower case.
 *
 * @throws InvalidLanguageException if the code is null or not a valid ISO 639-1 code
 */
public record Language(String code) {

    private static final Set<String> ISO_CODES = Set.of(Locale.getISOLanguages());

    public Language {
        if (code == null) {
            throw new InvalidLanguageException("Language code must not be null");
        }
        code = code.trim().toLowerCase(Locale.ROOT);
        if (!ISO_CODES.contains(code)) {
            throw new InvalidLanguageException(
                    "Invalid ISO 639-1 language code: '" + code + "'");
        }
    }

    /**
     * The English display name of the language (e.g. "Spanish" for "es"), derived from the code.
     */
    public String name() {
        return Locale.of(code).getDisplayLanguage(Locale.ENGLISH);
    }

    public static Language of(String code) {
        return new Language(code);
    }
}
