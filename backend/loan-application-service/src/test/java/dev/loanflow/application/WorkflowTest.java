package dev.loanflow.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

class WorkflowTest {
  private final ApplicationLedger ledger = mock(ApplicationLedger.class);
  private final ServicingClient accounts = mock(ServicingClient.class);
  private final ApplicationWorkflow flow =
      new ApplicationWorkflow(mock(ProfileClient.class), mock(TermsClient.class), accounts, ledger);

  @Test
  void minimumAgeUsesBirthday() {
    var p = new ProfileClient.Snapshot(1, 2, "Demo", BigDecimal.TEN, LocalDate.of(2008, 8, 1));
    assertThrows(
        ResponseStatusException.class,
        () -> ApplicationWorkflow.eligible(p, LocalDate.of(2026, 7, 31)));
    assertDoesNotThrow(() -> ApplicationWorkflow.eligible(p, LocalDate.of(2026, 8, 1)));
  }

  @Test
  void lostActivationResponseLeavesDecisionPendingThenRetryConfirms() {
    var x = new LoanRequest();
    x.id = 1L;
    x.userId = 2L;
    x.customerId = 3L;
    x.productId = 4L;
    x.tenure = 12;
    x.status = "APPROVED_PENDING_ACTIVATION";
    var pending = ApplicationView.from(x);
    when(ledger.change(1, 5, "UNDER_REVIEW", "APPROVED_PENDING_ACTIVATION", "OK"))
        .thenReturn(pending);
    when(accounts.activate(eq(1L), any()))
        .thenThrow(mock(feign.FeignException.class))
        .thenReturn(new ServicingClient.Account(9, 1));
    assertEquals(pending, flow.approve(1, 5, "OK"));
    verify(ledger, never()).confirm(anyLong(), anyLong(), anyLong());
    when(ledger.get(1, null)).thenReturn(pending);
    flow.retry(1, 5);
    verify(ledger).confirm(1, 9, 5);
  }

  @Test
  void invalidTransitionCreatesNoHistory() {
    var repo = mock(LoanRequestRepository.class);
    var history = mock(HistoryRepository.class);
    var x = new LoanRequest();
    x.status = "REJECTED";
    when(repo.locked(7)).thenReturn(Optional.of(x));
    assertThrows(
        ResponseStatusException.class,
        () -> new ApplicationLedger(repo, history).change(7, 1, "SUBMITTED", "UNDER_REVIEW", null));
    verifyNoInteractions(history);
  }
}
