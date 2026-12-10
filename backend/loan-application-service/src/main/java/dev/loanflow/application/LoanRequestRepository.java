package dev.loanflow.application;

import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;

interface LoanRequestRepository extends JpaRepository<LoanRequest,Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select x from LoanRequest x where x.id = :id")
    Optional<LoanRequest> locked(long id);
    @Query("""
        select x from LoanRequest x where (:owner is null or x.userId=:owner) and (:reviewer is null or x.reviewerId=:reviewer)
        and (:status='' or x.status=:status) and (lower(x.applicationNumber) like lower(concat('%',:q,'%'))
        or lower(x.customerName) like lower(concat('%',:q,'%'))) order by x.id desc
        """)
    List<LoanRequest> search(Long owner,Long reviewer,String status,String q,Pageable page);
    long countByStatus(String status);
}
