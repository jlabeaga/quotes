package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidSchoolException;
import com.example.quotes.domain.valueobject.Country;
import com.example.quotes.domain.valueobject.SchoolId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SchoolTest {

    static School.SchoolBuilder validBuilder() {
        return School.builder()
                .id(new SchoolId("school-1"))
                .name("London School")
                .country(Country.of("GB"))
                .address("1 Oxford Street, London");
    }

    @Test
    void build_createsSchool_whenAllFieldsArePresent() {
        assertDoesNotThrow(() -> validBuilder().build());
    }

    @Test
    void build_keepsValues() {
        School school = validBuilder().build();

        assertEquals(new SchoolId("school-1"), school.getId());
        assertEquals("London School", school.getName());
        assertEquals(Country.of("GB"), school.getCountry());
        assertEquals("1 Oxford Street, London", school.getAddress());
    }

    @Test
    void build_throwsInvalidSchoolException_whenAllFieldsAreMissing() {
        assertThrows(InvalidSchoolException.class, () -> School.builder().build());
    }

    @Test
    void build_throwsInvalidSchoolException_whenIdIsMissingOrBlank() {
        assertThrows(InvalidSchoolException.class, () -> validBuilder().id(null).build());
        assertThrows(InvalidSchoolException.class, () -> validBuilder().id(new SchoolId(null)).build());
        assertThrows(InvalidSchoolException.class, () -> validBuilder().id(new SchoolId(" ")).build());
    }

    @Test
    void build_throwsInvalidSchoolException_whenNameIsMissingOrBlank() {
        assertThrows(InvalidSchoolException.class, () -> validBuilder().name(null).build());
        assertThrows(InvalidSchoolException.class, () -> validBuilder().name(" ").build());
    }

    @Test
    void build_throwsInvalidSchoolException_whenCountryIsMissing() {
        assertThrows(InvalidSchoolException.class, () -> validBuilder().country(null).build());
    }

    @Test
    void build_throwsInvalidSchoolException_whenAddressIsMissingOrBlank() {
        assertThrows(InvalidSchoolException.class, () -> validBuilder().address(null).build());
        assertThrows(InvalidSchoolException.class, () -> validBuilder().address("").build());
    }
}
