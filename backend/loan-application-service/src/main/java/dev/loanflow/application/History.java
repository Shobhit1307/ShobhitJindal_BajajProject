package dev.loanflow.application;

import java.time.*;
import java.math.*;
import jakarta.persistence.*;

@Entity
@Table(name="application_status_history")
class History {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long applicationId;
    String status;
    Long actorId;
    String remarks;
    LocalDateTime createdAt;
}
