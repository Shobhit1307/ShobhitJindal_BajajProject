package dev.loanflow.servicing;

import static java.math.RoundingMode.HALF_UP;

import java.math.*;
import java.time.*;
import java.util.*;

final class Schedule {
  static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

  record Row(
      int number, LocalDate dueDate, BigDecimal principal, BigDecimal interest, BigDecimal total) {}

  static List<Row> build(BigDecimal principal, BigDecimal annual, int months, LocalDate opened) {
    var emi = Finance.emi(principal, annual, months);
    var balance = principal;
    var rows = new ArrayList<Row>();
    for (int n = 1; n <= months; n++) {
      var interest = balance.multiply(Finance.monthlyRate(annual), Finance.MC).setScale(2, HALF_UP);
      // Leave at least one paisa for each remaining installment.
      var part =
          n == months
              ? balance
              : emi.subtract(interest)
                  .max(BigDecimal.ZERO)
                  .min(balance.subtract(BigDecimal.valueOf(months - n, 2)));
      if (part.signum() < 0) throw new IllegalArgumentException("Principal too small for tenure");
      rows.add(new Row(n, opened.plusMonths(n), part, interest, part.add(interest)));
      balance = balance.subtract(part);
    }
    return rows;
  }
}
