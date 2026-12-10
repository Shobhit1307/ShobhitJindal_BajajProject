package dev.loanflow.product;

import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

interface ProductRepository extends JpaRepository<Product, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select x from Product x where x.id = :id")
  Optional<Product> locked(long id);

  @Query(
      "select p from Product p where (:all = true or p.active = true) and lower(p.productName) like"
          + " lower(concat('%',:q,'%')) and (:category = '' or p.category = :category) order by"
          + " p.productName")
  List<Product> search(String q, String category, boolean all, Pageable page);
}
