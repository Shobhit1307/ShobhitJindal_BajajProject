package dev.loanflow.auth;

import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;

interface IdentityRepository extends JpaRepository<Identity,Long> {
    Optional<Identity> findByEmail(String email);
}
