package com.tradealert.repository;

import com.tradealert.model.Alert;
import com.tradealert.model.AlertStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByStatus(AlertStatus status);
    List<Alert> findByUserIdAndStatusNot(Long userId, AlertStatus status);
    List<Alert> findByUserId(Long userId);
    Page<Alert> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT a FROM Alert a WHERE a.ticker.id = :tickerId AND a.status = :status AND a.threshold <= :price")
    List<Alert> findTriggerableAboveAlerts(@Param("tickerId") Long tickerId, @Param("status") AlertStatus status, @Param("price") BigDecimal price);

    @Query("SELECT a FROM Alert a WHERE a.ticker.id = :tickerId AND a.status = :status AND a.threshold >= :price")
    List<Alert> findTriggerableBelowAlerts(@Param("tickerId") Long tickerId, @Param("status") AlertStatus status, @Param("price") BigDecimal price);
}
