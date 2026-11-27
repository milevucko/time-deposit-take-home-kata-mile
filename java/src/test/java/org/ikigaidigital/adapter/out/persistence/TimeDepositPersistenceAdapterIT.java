package org.ikigaidigital.adapter.out.persistence;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.ikigaidigital.TestcontainersConfiguration;
import org.ikigaidigital.TimeDeposit;
import org.ikigaidigital.TimeDepositTables;
import org.ikigaidigital.domain.TimeDepositWithWithdrawals;
import org.ikigaidigital.domain.Withdrawal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import(TestcontainersConfiguration.class)
class TimeDepositPersistenceAdapterIT {

    @Autowired
    private TimeDepositPersistenceAdapter adapter;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private TimeDepositTables tables;

    @BeforeEach
    void emptyTables(@Autowired JdbcClient jdbc) {
        tables = new TimeDepositTables(jdbc);
        tables.clear();
    }

    @Test
    void updateAllStoresTheChangedBalances() {
        tables.insertDeposit(1, "basic", "1234.57", 31);
        tables.insertDeposit(2, "student", "100.00", 40);

        // 1234.57 + 1.03 is 1235.6000000000001 as a double; it must be stored as 1235.60
        adapter.updateAllBalances(
                deposits -> deposits.forEach(deposit -> deposit.setBalance(deposit.getBalance() + 1.03)));

        assertThat(tables.balancesOrderedById())
                .containsExactly(new BigDecimal("1235.60"), new BigDecimal("101.03"));
    }

    @Test
    void findAllWithWithdrawalsReturnsEachDepositWithItsOwnWithdrawalsOldestFirst() {
        tables.insertDeposit(1, "basic", "1000.00", 31);
        tables.insertDeposit(2, "premium", "2000.00", 60);
        tables.insertWithdrawal(10, 1, "50.00", "2026-02-01");
        tables.insertWithdrawal(11, 1, "25.50", "2026-01-15");

        List<TimeDepositWithWithdrawals> result = adapter.findAllWithWithdrawals();

        assertThat(result).hasSize(2);
        assertDeposit(result.get(0).timeDeposit(), 1, "basic", 1000.00, 31);
        assertThat(result.get(0).withdrawals()).containsExactly(
                new Withdrawal(11, new BigDecimal("25.50"), LocalDate.of(2026, 1, 15)),
                new Withdrawal(10, new BigDecimal("50.00"), LocalDate.of(2026, 2, 1)));
        assertDeposit(result.get(1).timeDeposit(), 2, "premium", 2000.00, 60);
        assertThat(result.get(1).withdrawals()).isEmpty();
    }

    @Test
    void findAllWithWithdrawalsUsesOneQueryRegardlessOfTheNumberOfDeposits() {
        for (int id = 1; id <= 5; id++) {
            tables.insertDeposit(id, "basic", "100.00", 31);
            tables.insertWithdrawal(100 + id, id, "1.00", "2026-01-01");
        }
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        adapter.findAllWithWithdrawals();

        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }

    private static void assertDeposit(TimeDeposit deposit, int id, String planType, double balance, int days) {
        assertThat(deposit.getId()).isEqualTo(id);
        assertThat(deposit.getPlanType()).isEqualTo(planType);
        assertThat(deposit.getBalance()).isEqualTo(balance);
        assertThat(deposit.getDays()).isEqualTo(days);
    }
}
