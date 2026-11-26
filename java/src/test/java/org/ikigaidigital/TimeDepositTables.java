package org.ikigaidigital;

import org.springframework.jdbc.core.simple.JdbcClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Test fixture that writes and reads the tables with plain SQL, independent of the code under test. */
public class TimeDepositTables {

    private final JdbcClient jdbc;

    public TimeDepositTables(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void clear() {
        jdbc.sql("DELETE FROM withdrawals").update();
        jdbc.sql("DELETE FROM timeDeposits").update();
    }

    public void insertDeposit(int id, String planType, String balance, int days) {
        jdbc.sql("INSERT INTO timeDeposits (id, planType, days, balance) VALUES (?, ?, ?, ?)")
                .params(id, planType, days, new BigDecimal(balance))
                .update();
    }

    public void insertWithdrawal(int id, int timeDepositId, String amount, String date) {
        jdbc.sql("INSERT INTO withdrawals (id, timeDepositId, amount, date) VALUES (?, ?, ?, ?)")
                .params(id, timeDepositId, new BigDecimal(amount), LocalDate.parse(date))
                .update();
    }

    public List<BigDecimal> balancesOrderedById() {
        return jdbc.sql("SELECT balance FROM timeDeposits ORDER BY id").query(BigDecimal.class).list();
    }
}
