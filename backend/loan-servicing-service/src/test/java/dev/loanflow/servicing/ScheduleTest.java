package dev.loanflow.servicing;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.*;

class ScheduleTest {
  @Test
  void zeroInterestAndShortFebruary() {
    var rows =
        Schedule.build(new BigDecimal("100.00"), BigDecimal.ZERO, 3, LocalDate.of(2024, 1, 31));
    assertEquals(new BigDecimal("33.33"), rows.get(0).total());
    assertEquals(new BigDecimal("33.34"), rows.get(2).total());
    assertEquals(LocalDate.of(2024, 2, 29), rows.get(0).dueDate());
    assertEquals(LocalDate.of(2024, 3, 31), rows.get(1).dueDate());
  }

  @Test
  void reducingBalanceMatchesIndependentExample() {
    assertEquals(
        new BigDecimal("8884.88"), Finance.emi(new BigDecimal("100000"), new BigDecimal("12"), 12));
  }

  @Test
  void principalAlwaysReconcilesAcrossTenures() {
    for (int months : new int[] {1, 2, 12, 60, 120, 360})
      for (String rate : new String[] {"0", "0.0001", "9.1234", "60"}) {
        var p = new BigDecimal("12000.37");
        var rows = Schedule.build(p, new BigDecimal(rate), months, LocalDate.of(2025, 1, 31));
        assertEquals(months, rows.size());
        assertEquals(
            p, rows.stream().map(Schedule.Row::principal).reduce(BigDecimal.ZERO, BigDecimal::add));
        assertTrue(
            rows.stream().allMatch(r -> r.principal().signum() >= 0 && r.interest().signum() >= 0));
      }
  }
}
