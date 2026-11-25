package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.entity.Insurance;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.example.quotes.domain.valueobject.SelectionFixtures.insurance;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InsuranceSelectionTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 10);
    private static final LocalDate END = LocalDate.of(2027, 2, 6);

    @Test
    void create_keepsValues() {
        Insurance insurance = insurance("school-1");

        InsuranceSelection selection = new InsuranceSelection(insurance, START, END);

        assertEquals(insurance, selection.insurance());
        assertEquals(START, selection.startDate());
        assertEquals(END, selection.endDate());
    }

    @Test
    void create_throwsInvalidQuoteInputException_whenInsuranceIsMissing() {
        assertThrows(InvalidQuoteInputException.class, () -> new InsuranceSelection(null, START, END));
    }

    @Test
    void create_throwsInvalidQuoteInputException_whenADateIsMissing() {
        Insurance insurance = insurance("school-1");
        assertThrows(InvalidQuoteInputException.class, () -> new InsuranceSelection(insurance, null, END));
        assertThrows(InvalidQuoteInputException.class, () -> new InsuranceSelection(insurance, START, null));
    }

    @Test
    void create_allowsEndDateEqualToStartDate() {
        Insurance insurance = insurance("school-1");
        assertDoesNotThrow(() -> new InsuranceSelection(insurance, START, START));
    }

    @Test
    void create_throwsInvalidQuoteInputException_whenEndDateIsBeforeStartDate() {
        Insurance insurance = insurance("school-1");
        assertThrows(InvalidQuoteInputException.class,
                () -> new InsuranceSelection(insurance, START, START.minusDays(1)));
    }
}
