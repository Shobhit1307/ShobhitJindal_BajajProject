package dev.loanflow.servicing;

import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

interface LoanRepository extends JpaRepository<Loan, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select x from Loan x where x.id = :id")
  Optional<Loan> locked(long id);

  Optional<Loan> findByApplicationId(long applicationId);

  List<Loan> findByUserIdOrderByIdDesc(long userId);

  @Modifying
  @Query(
      value =
          """
INSERT INTO loan_accounts(application_id,account_number,user_id,customer_id,product_id,product_name,principal,
annual_interest_rate,tenure,emi,outstanding,status,opened_on)
VALUES (:applicationId,:number,:userId,:customerId,:productId,:productName,:principal,:rate,:tenure,:emi,:principal,'OPEN',:opened)
ON DUPLICATE KEY UPDATE id=id
""",
      nativeQuery = true)
  void ensure(
      long applicationId,
      String number,
      long userId,
      long customerId,
      long productId,
      String productName,
      java.math.BigDecimal principal,
      java.math.BigDecimal rate,
      int tenure,
      java.math.BigDecimal emi,
      java.time.LocalDate opened);
}
