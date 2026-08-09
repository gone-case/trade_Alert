package com.tradealert.repository;

import com.tradealert.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class AlertRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AlertRepository alertRepository;

    @Test
    @DisplayName("Should find active alerts filtered by status")
    void testFindByStatus() {
        User user = entityManager.persist(User.builder().username("john_doe").email("john@example.com").password("hashed_pass").role(Role.USER).build());
        Ticker ticker = entityManager.persist(Ticker.builder().symbol("AAPL").lastPrice(new BigDecimal("150.00")).build());

        Alert activeAlert = entityManager.persist(Alert.builder()
                .user(user)
                .ticker(ticker)
                .conditionType(ConditionType.ABOVE)
                .threshold(new BigDecimal("160.00"))
                .status(AlertStatus.ACTIVE)
                .build());

        Alert pausedAlert = entityManager.persist(Alert.builder()
                .user(user)
                .ticker(ticker)
                .conditionType(ConditionType.BELOW)
                .threshold(new BigDecimal("140.00"))
                .status(AlertStatus.PAUSED)
                .build());

        List<Alert> activeList = alertRepository.findByStatus(AlertStatus.ACTIVE);
        assertEquals(1, activeList.size());
        assertEquals(activeAlert.getId(), activeList.get(0).getId());
    }

    @Test
    @DisplayName("Should evaluate indexed query for triggerable ABOVE alerts")
    void testFindTriggerableAboveAlerts() {
        User user = entityManager.persist(User.builder().username("jane_doe").email("jane@example.com").password("hashed_pass").role(Role.USER).build());
        Ticker ticker = entityManager.persist(Ticker.builder().symbol("TSLA").lastPrice(new BigDecimal("200.00")).build());

        Alert alert1 = entityManager.persist(Alert.builder()
                .user(user)
                .ticker(ticker)
                .conditionType(ConditionType.ABOVE)
                .threshold(new BigDecimal("180.00"))
                .status(AlertStatus.ACTIVE)
                .build());

        Alert alert2 = entityManager.persist(Alert.builder()
                .user(user)
                .ticker(ticker)
                .conditionType(ConditionType.ABOVE)
                .threshold(new BigDecimal("220.00"))
                .status(AlertStatus.ACTIVE)
                .build());

        // Price is 200.00, so threshold <= 200.00 (alert1 with threshold 180.00) should trigger
        List<Alert> triggerable = alertRepository.findTriggerableAboveAlerts(ticker.getId(), AlertStatus.ACTIVE, new BigDecimal("200.00"));
        assertEquals(1, triggerable.size());
        assertEquals(alert1.getId(), triggerable.get(0).getId());
    }

    @Test
    @DisplayName("Should find alerts belonging to specific user excluding DELETED status")
    void testFindByUserIdAndStatusNot() {
        User user = entityManager.persist(User.builder().username("mark_trader").email("mark@example.com").password("hashed_pass").role(Role.USER).build());
        Ticker ticker = entityManager.persist(Ticker.builder().symbol("NVDA").lastPrice(new BigDecimal("120.00")).build());

        Alert activeAlert = entityManager.persist(Alert.builder()
                .user(user)
                .ticker(ticker)
                .conditionType(ConditionType.ABOVE)
                .threshold(new BigDecimal("130.00"))
                .status(AlertStatus.ACTIVE)
                .build());

        Alert deletedAlert = entityManager.persist(Alert.builder()
                .user(user)
                .ticker(ticker)
                .conditionType(ConditionType.BELOW)
                .threshold(new BigDecimal("100.00"))
                .status(AlertStatus.DELETED)
                .build());

        List<Alert> userAlerts = alertRepository.findByUserIdAndStatusNot(user.getId(), AlertStatus.DELETED);
        assertEquals(1, userAlerts.size());
        assertEquals(activeAlert.getId(), userAlerts.get(0).getId());
    }
}
