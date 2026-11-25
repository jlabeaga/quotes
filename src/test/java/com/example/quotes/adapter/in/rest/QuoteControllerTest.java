package com.example.quotes.adapter.in.rest;

import com.example.quotes.application.exception.CourseNotFoundException;
import com.example.quotes.application.port.in.CalculateQuoteCommand;
import com.example.quotes.application.port.in.CalculateQuoteUseCase;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import com.example.quotes.domain.valueobject.CourseId;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.QuoteOutput;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuoteController.class)
class QuoteControllerTest {

    private static final String VALID_REQUEST = """
            {
              "email": "john@example.com",
              "countryOfResidence": "ES",
              "course": {"id": "course-1", "startDate": "2027-01-11", "endDate": "2027-02-08"},
              "accommodation": {"id": "acc-1", "startDate": "2027-01-11", "endDate": "2027-02-08"},
              "insurance": {"id": "ins-1", "startDate": "2027-01-11", "endDate": "2027-02-08"},
              "arrivalTransportId": "tr-arrival",
              "departureTransportId": "tr-departure"
            }
            """;

    private static final String COURSE_ONLY_REQUEST = """
            {
              "email": "john@example.com",
              "countryOfResidence": "ES",
              "course": {"id": "course-1", "startDate": "2027-01-11", "endDate": "2027-02-08"}
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CalculateQuoteUseCase calculateQuote;

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount));
    }

    private org.springframework.test.web.servlet.ResultActions postQuote(String body) throws Exception {
        return mockMvc.perform(post("/api/quotes").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    // --- success -----------------------------------------------------------

    @Test
    void calculate_returns200WithTheSubtotalsAndTheTotal() throws Exception {
        QuoteOutput output = new QuoteOutput();
        output.setCourseSubtotal(money("900"));
        output.setAccommodationSubtotal(money("560"));
        output.setInsuranceSubtotal(money("72.50"));
        output.setArrivalTransportSubtotal(money("40"));
        output.setDepartureTransportSubtotal(money("45"));
        output.setTotal(money("1617.50"));
        when(calculateQuote.calculate(any())).thenReturn(output);

        postQuote(VALID_REQUEST)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseSubtotal").value(900.00))
                .andExpect(jsonPath("$.accommodationSubtotal").value(560.00))
                .andExpect(jsonPath("$.insuranceSubtotal").value(72.50))
                .andExpect(jsonPath("$.arrivalTransportSubtotal").value(40.00))
                .andExpect(jsonPath("$.departureTransportSubtotal").value(45.00))
                .andExpect(jsonPath("$.total").value(1617.50));
    }

    @Test
    void calculate_passesTheMappedCommandToTheUseCase() throws Exception {
        when(calculateQuote.calculate(any())).thenReturn(new QuoteOutput());

        postQuote(VALID_REQUEST).andExpect(status().isOk());

        ArgumentCaptor<CalculateQuoteCommand> captor = ArgumentCaptor.forClass(CalculateQuoteCommand.class);
        verify(calculateQuote).calculate(captor.capture());
        CalculateQuoteCommand command = captor.getValue();
        assertEquals("john@example.com", command.email().value());
        assertEquals("ES", command.countryOfResidence().code());
        assertEquals("course-1", command.course().courseId().getValue());
        assertEquals("acc-1", command.accommodation().accommodationId().getValue());
        assertEquals("ins-1", command.insurance().insuranceId().getValue());
        assertEquals("tr-arrival", command.arrivalTransportId().getValue());
        assertEquals("tr-departure", command.departureTransportId().getValue());
    }

    @Test
    void calculate_acceptsARequestWithOnlyTheCourse() throws Exception {
        QuoteOutput output = new QuoteOutput();
        output.setCourseSubtotal(money("900"));
        output.setTotal(money("900"));
        when(calculateQuote.calculate(any())).thenReturn(output);

        postQuote(COURSE_ONLY_REQUEST)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(900.00))
                .andExpect(jsonPath("$.accommodationSubtotal").doesNotExist());
    }

    // --- 400: shape of the request -----------------------------------------

    @Test
    void calculate_returns400WithTheFieldErrors_whenRequiredFieldsAreMissing() throws Exception {
        postQuote("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid quote request"))
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.countryOfResidence").exists())
                .andExpect(jsonPath("$.errors.course").exists());
        verifyNoInteractions(calculateQuote);
    }

    @Test
    void calculate_returns400WithTheNestedFieldErrors_whenAProductPeriodIsIncomplete() throws Exception {
        postQuote("""
                {
                  "email": "john@example.com",
                  "countryOfResidence": "ES",
                  "course": {"id": "course-1"}
                }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['course.startDate']").exists())
                .andExpect(jsonPath("$.errors['course.endDate']").exists());
    }

    @Test
    void calculate_returns400_whenTheBodyIsNotValidJson() throws Exception {
        postQuote("{not json")
                .andExpect(status().isBadRequest());
        verifyNoInteractions(calculateQuote);
    }

    @Test
    void calculate_returns400_whenADateHasAnInvalidFormat() throws Exception {
        postQuote("""
                {
                  "email": "john@example.com",
                  "countryOfResidence": "ES",
                  "course": {"id": "course-1", "startDate": "11/01/2027", "endDate": "2027-02-08"}
                }
                """)
                .andExpect(status().isBadRequest());
    }

    // --- 400: domain rules -------------------------------------------------

    @Test
    void calculate_returns400_whenTheEmailIsNotValid() throws Exception {
        postQuote(COURSE_ONLY_REQUEST.replace("john@example.com", "not-an-email"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid quote request"))
                .andExpect(jsonPath("$.detail").value("Invalid email address: 'not-an-email'"));
        verifyNoInteractions(calculateQuote);
    }

    @Test
    void calculate_returns400_whenTheCountryIsNotValid() throws Exception {
        postQuote(COURSE_ONLY_REQUEST.replace("\"ES\"", "\"XX\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid quote request"));
        verifyNoInteractions(calculateQuote);
    }

    @Test
    void calculate_returns400_whenThePeriodHasTheEndDateBeforeTheStartDate() throws Exception {
        postQuote(COURSE_ONLY_REQUEST.replace("2027-02-08", "2027-01-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid quote request"));
        verifyNoInteractions(calculateQuote);
    }

    @Test
    void calculate_returns400_whenTheUseCaseRejectsTheInput() throws Exception {
        when(calculateQuote.calculate(any())).thenThrow(
                new InvalidQuoteInputException("Accommodation school (school-2) must be the same as the course school (school-1)"));

        postQuote(VALID_REQUEST)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid quote request"))
                .andExpect(jsonPath("$.detail")
                        .value("Accommodation school (school-2) must be the same as the course school (school-1)"));
    }

    // --- 404 and 500 -------------------------------------------------------

    @Test
    void calculate_returns404_whenAProductDoesNotExist() throws Exception {
        when(calculateQuote.calculate(any())).thenThrow(new CourseNotFoundException(new CourseId("course-1")));

        postQuote(VALID_REQUEST)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"))
                .andExpect(jsonPath("$.detail").value("Course not found: course-1"));
    }

    @Test
    void calculate_returns500WithoutLeakingDetails_whenSomethingUnexpectedFails() throws Exception {
        when(calculateQuote.calculate(any())).thenThrow(new IllegalStateException("db password is hunter2"));

        postQuote(VALID_REQUEST)
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Internal server error"))
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred"));
    }

    // --- other -------------------------------------------------------------

    @Test
    void calculate_returns405_whenTheMethodIsNotPost() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/quotes"))
                .andExpect(status().isMethodNotAllowed());
    }
}
