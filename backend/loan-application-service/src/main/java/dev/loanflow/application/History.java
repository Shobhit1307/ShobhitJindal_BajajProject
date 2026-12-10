package dev.loanflow.application;

import jakarta.persistence.*;
import java.math.*;
import java.time.*;

@Entity
@Table(name = "application_status_history")
class History {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  Long applicationId;
  String status;
  Long actorId;
  String remarks;
  LocalDateTime createdAt;
}
