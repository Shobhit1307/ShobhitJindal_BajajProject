package dev.loanflow.auth;

import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

interface IdentityRepository extends JpaRepository<Identity, Long> {
  Optional<Identity> findByEmail(String email);
}
