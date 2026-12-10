package dev.loanflow.servicing;

import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;

interface PaymentRepository extends JpaRepository<Payment,Long> {
    Optional<Payment> findByLoanIdAndRequestKey(long id,String key);
    List<Payment> findByLoanIdOrderByIdDesc(long id);
}
