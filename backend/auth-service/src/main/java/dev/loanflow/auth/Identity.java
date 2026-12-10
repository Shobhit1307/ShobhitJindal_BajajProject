package dev.loanflow.auth;

import jakarta.persistence.*;
import java.math.*;
import java.time.*;

@Entity
@Table(name = "users")
class Identity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  String email;
  String passwordHash;
  String role;
  String accountStatus;
  LocalDateTime createdAt;
  LocalDateTime updatedAt;
}
