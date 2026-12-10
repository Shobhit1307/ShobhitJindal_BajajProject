package dev.loanflow.application;

import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

interface HistoryRepository extends JpaRepository<History, Long> {
  List<History> findByApplicationIdOrderById(long id);
}
