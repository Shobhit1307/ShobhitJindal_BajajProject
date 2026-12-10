package dev.loanflow.customer;

import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

interface ProfileRepository extends JpaRepository<Profile, Long> {
  Optional<Profile> findByUserId(long userId);
}
