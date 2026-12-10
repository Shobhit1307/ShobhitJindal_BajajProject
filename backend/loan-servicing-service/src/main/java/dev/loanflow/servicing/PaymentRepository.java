package dev.loanflow.servicing;

import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

interface PaymentRepository extends JpaRepository<Payment, Long> {
  Optional<Payment> findByLoanIdAndRequestKey(long id, String key);

  List<Payment> findByLoanIdOrderByIdDesc(long id);
}
