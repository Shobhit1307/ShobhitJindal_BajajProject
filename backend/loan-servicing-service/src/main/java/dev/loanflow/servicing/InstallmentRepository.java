package dev.loanflow.servicing;

import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;

interface InstallmentRepository extends JpaRepository<Installment,Long> {
    List<Installment> findByLoanIdOrderByInstallmentNumber(long id);
    Optional<Installment> findFirstByLoanIdAndPaidFalseOrderByInstallmentNumber(long id);
    boolean existsByLoanId(long id);
}
