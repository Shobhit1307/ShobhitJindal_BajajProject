package dev.loanflow.application;

import static org.springframework.http.HttpStatus.*;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Service
class ApplicationLedger {
  private final LoanRequestRepository requests;
  private final HistoryRepository history;

  ApplicationLedger(LoanRequestRepository requests, HistoryRepository history) {
    this.requests = requests;
    this.history = history;
  }

  private void event(LoanRequest x, String status, long actor, String remarks) {
    x.status = status;
    x.updatedAt = LocalDateTime.now(ZoneOffset.UTC);
    requests.save(x);
    var h = new History();
    h.applicationId = x.id;
    h.status = status;
    h.actorId = actor;
    h.remarks = remarks;
    h.createdAt = x.updatedAt;
    history.save(h);
  }

  @Transactional
  ApplicationView submit(
      long user, ApplicationInput input, ProfileClient.Snapshot p, TermsClient.Terms t) {
    var x = new LoanRequest();
    x.applicationNumber = "APP-" + UUID.randomUUID();
    x.userId = user;
    x.customerId = p.id();
    x.productId = t.id();
    x.customerName = p.name();
    x.monthlyIncome = p.monthlyIncome();
    x.productName = t.productName();
    x.annualInterestRate = t.annualInterestRate();
    x.amount = input.amount();
    x.tenure = input.tenure();
    x.createdAt = LocalDateTime.now(ZoneOffset.UTC);
    event(x, "SUBMITTED", user, null);
    return ApplicationView.from(x);
  }

  @Transactional
  ApplicationView change(long id, long actor, String expected, String target, String remark) {
    var x = requests.locked(id).orElseThrow(this::missing);
    if (!x.status.equals(expected))
      throw new ResponseStatusException(CONFLICT, "Expected application state " + expected);
    if (target.equals("REJECTED") && (remark == null || remark.isBlank()))
      throw new ResponseStatusException(BAD_REQUEST, "Rejection remarks required");
    x.reviewerId = actor;
    x.remarks = remark;
    event(x, target, actor, remark);
    return ApplicationView.from(x);
  }

  @Transactional
  ApplicationView confirm(long id, long account, long actor) {
    var x = requests.locked(id).orElseThrow(this::missing);
    if (x.status.equals("APPROVED") && Objects.equals(x.accountId, account))
      return ApplicationView.from(x);
    if (!x.status.equals("APPROVED_PENDING_ACTIVATION"))
      throw new ResponseStatusException(CONFLICT, "No pending activation");
    x.accountId = account;
    event(x, "APPROVED", actor, "Loan account confirmed");
    return ApplicationView.from(x);
  }

  ResponseStatusException missing() {
    return new ResponseStatusException(NOT_FOUND, "Application not found");
  }

  ApplicationView get(long id, Long owner) {
    return requests
        .findById(id)
        .filter(x -> owner == null || x.userId.equals(owner))
        .map(ApplicationView::from)
        .orElseThrow(this::missing);
  }

  record Detail(ApplicationView application, List<HistoryView> history) {}

  @Transactional(readOnly = true)
  Detail detail(long id, Long owner) {
    return new Detail(
        get(id, owner),
        history.findByApplicationIdOrderById(id).stream().map(HistoryView::from).toList());
  }

  List<ApplicationView> list(
      Long owner, Long reviewer, String status, String q, int page, int size) {
    if (page < 0 || size < 1 || size > 100)
      throw new ResponseStatusException(BAD_REQUEST, "Invalid page or size");
    return requests
        .search(
            owner, reviewer, status, q, org.springframework.data.domain.PageRequest.of(page, size))
        .stream()
        .map(ApplicationView::from)
        .toList();
  }

  Map<String, Long> counts() {
    var counts = new LinkedHashMap<String, Long>();
    for (String s :
        List.of("SUBMITTED", "UNDER_REVIEW", "REJECTED", "APPROVED_PENDING_ACTIVATION", "APPROVED"))
      counts.put(s, requests.countByStatus(s));
    return counts;
  }
}
