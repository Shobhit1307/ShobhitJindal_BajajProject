package dev.loanflow.customer;

import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;

interface ProfileRepository extends JpaRepository<Profile,Long> {
    Optional<Profile> findByUserId(long userId);
}
