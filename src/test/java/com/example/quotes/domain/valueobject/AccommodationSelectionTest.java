package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.entity.Accommodation;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.example.quotes.domain.valueobject.SelectionFixtures.accommodation;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccommodationSelectionTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 10);
    private static final LocalDate END = LocalDate.of(2027, 2, 6);

    @Test
    void create_keepsValues() {
        Accommodation accommodation = accommodation("school-1");

        AccommodationSelection selection = new AccommodationSelection(accommodation, START, END);

        assertEquals(accommodation, selection.accommodation());
        assertEquals(START, selection.startDate());
        assertEquals(END, selection.endDate());
    }

    @Test
    void create_throwsInvalidQuoteInputException_whenAccommodationIsMissing() {
        assertThrows(InvalidQuoteInputException.class, () -> new AccommodationSelection(null, START, END));
    }

    @Test
    void create_throwsInvalidQuoteInputException_whenADateIsMissing() {
        Accommodation accommodation = accommodation("school-1");
        assertThrows(InvalidQuoteInputException.class, () -> new AccommodationSelection(accommodation, null, END));
        assertThrows(InvalidQuoteInputException.class, () -> new AccommodationSelection(accommodation, START, null));
    }

    @Test
    void create_allowsEndDateEqualToStartDate() {
        Accommodation accommodation = accommodation("school-1");
        assertDoesNotThrow(() -> new AccommodationSelection(accommodation, START, START));
    }

    @Test
    void create_throwsInvalidQuoteInputException_whenEndDateIsBeforeStartDate() {
        Accommodation accommodation = accommodation("school-1");
        assertThrows(InvalidQuoteInputException.class,
                () -> new AccommodationSelection(accommodation, START, START.minusDays(1)));
    }
}
