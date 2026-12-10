package dev.loanflow.servicing;

import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

interface InstallmentRepository extends JpaRepository<Installment, Long> {
  List<Installment> findByLoanIdOrderByInstallmentNumber(long id);

  Optional<Installment> findFirstByLoanIdAndPaidFalseOrderByInstallmentNumber(long id);

  boolean existsByLoanId(long id);
}
