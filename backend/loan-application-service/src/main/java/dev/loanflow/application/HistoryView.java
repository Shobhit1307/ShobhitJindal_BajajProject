package dev.loanflow.application;

import java.math.*;
import java.time.*;

record HistoryView(
    Long id,
    Long applicationId,
    String status,
    Long actorId,
    String remarks,
    LocalDateTime createdAt) {
  static HistoryView from(History x) {
    return new HistoryView(x.id, x.applicationId, x.status, x.actorId, x.remarks, x.createdAt);
  }
}
