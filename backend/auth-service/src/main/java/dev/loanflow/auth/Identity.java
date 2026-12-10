package dev.loanflow.auth;

import java.time.*;
import java.math.*;
import jakarta.persistence.*;

@Entity
@Table(name="users")
class Identity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String email;
    String passwordHash;
    String role;
    String accountStatus;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
