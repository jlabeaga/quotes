package com.example.quotes.domain.service;

import com.example.quotes.domain.entity.Course;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import com.example.quotes.domain.valueobject.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class QuoteCalculator {

  /**
   * @throws InvalidQuoteInputException if the input is null
   */
  public QuoteOutput calculate(QuoteInput input) {

    if (input == null) {
      throw new InvalidQuoteInputException("Quote input must not be empty");
    }

    QuoteOutput output = new QuoteOutput();
    output.setCurrency(input.getDestinationCountry().currency());
    Money total = Money.ZERO;
    Money subtotal;

    subtotal = calculateSubtotal(input.getCourse());
    output.setCourseSubtotal(subtotal);
    total = total.add(subtotal);

    if( input.getAccommodation() != null ) {
      subtotal = calculateSubtotal(input.getAccommodation());
      output.setAccommodationSubtotal(subtotal);
      total = total.add(subtotal);
    }

    if( input.getInsurance() != null ) {
      subtotal = calculateSubtotal(input.getInsurance());
      output.setInsuranceSubtotal(subtotal);
      total = total.add(subtotal);
    }

    if( input.getArrivalTransport() != null ) {
      subtotal = input.getArrivalTransport().getUnitPrice();
      output.setArrivalTransportSubtotal(subtotal);
      total = total.add(subtotal);
    }

    if( input.getDepartureTransport() != null ) {
      subtotal = input.getDepartureTransport().getUnitPrice();
      output.setDepartureTransportSubtotal(subtotal);
      total = total.add(subtotal);
    }

    output.setTotal(total);

    return output;
  }

  private Money calculateSubtotal(CourseSelection selection) {

    Course course = selection.course();

    if (course.getType() == CourseType.FIXED_LENGTH) {

      return course.getUnitPrice();

    } else if (course.getType() == CourseType.FLEXIBLE_DURATION) {

      int nWeeks = weeksBetween(selection.startDate(), selection.endDate());
      return course.getUnitPrice().multiply(nWeeks);

    } else if (course.getType() == CourseType.PER_DAY) {

      int nDays = daysBetween(selection.startDate(), selection.endDate()) + 1; // the end day is charged
      return course.getUnitPrice().multiply(nDays);

    } else {

      throw new InvalidQuoteInputException("Invalid course type");

    }
  }

  private Money calculateSubtotal(AccommodationSelection selection) {
    return
      selection
        .accommodation()
        .getUnitPrice()
        .multiply(
          daysBetween(
            selection.startDate(),
            selection.endDate()));
  }

  private Money calculateSubtotal(InsuranceSelection selection) {
    return
      selection
        .insurance()
        .getUnitPrice()
        .multiply(
          daysBetween(
            selection.startDate(),
            selection.endDate()) + 1); // the end day is charged
  }

  /** Incomplete weeks count as a complete week, so a course lasts at least one week. */
  private int weeksBetween(LocalDate startDate, LocalDate endDate) {
    int days = daysBetween(startDate, endDate);
    return Math.max(1, (days + 6) / 7);
  }

  private int daysBetween(LocalDate startDate, LocalDate endDate) {
    return Math.toIntExact(ChronoUnit.DAYS.between(startDate, endDate));
  }
}
