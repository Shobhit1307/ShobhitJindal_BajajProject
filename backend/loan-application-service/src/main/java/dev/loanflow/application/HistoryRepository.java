package dev.loanflow.application;

import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;

interface HistoryRepository extends JpaRepository<History,Long> {
    List<History> findByApplicationIdOrderById(long id);
}
