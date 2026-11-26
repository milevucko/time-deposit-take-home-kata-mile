package org.ikigaidigital.adapter.in.web;

import org.ikigaidigital.TestcontainersConfiguration;
import org.ikigaidigital.TimeDepositTables;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** Runs both endpoints through the whole application against PostgreSQL. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class TimeDepositControllerIT {

    @Autowired
    private MockMvcTester mvc;

    private TimeDepositTables tables;

    @BeforeEach
    void emptyTables(@Autowired JdbcClient jdbc) {
        tables = new TimeDepositTables(jdbc);
        tables.clear();
    }

    @Test
    void getReturnsAllDepositsWithTheirWithdrawals() {
        tables.insertDeposit(1, "basic", "1000.50", 31);
        tables.insertDeposit(2, "premium", "2000.25", 60);
        tables.insertWithdrawal(10, 1, "50.75", "2026-01-15");

        assertThat(mvc.get().uri("/time-deposits"))
                .hasStatusOk()
                .bodyJson().isStrictlyEqualTo("""
                        [
                          {"id": 1, "planType": "basic", "balance": 1000.5, "days": 31,
                           "withdrawals": [{"id": 10, "amount": 50.75, "date": "2026-01-15"}]},
                          {"id": 2, "planType": "premium", "balance": 2000.25, "days": 60, "withdrawals": []}
                        ]
                        """);
    }

    /** The interest rules themselves are covered by TimeDepositCalculatorTest; this checks they are applied and stored. */
    @Test
    void postAddsOneMonthOfInterestToEveryStoredBalance() {
        tables.insertDeposit(1, "basic", "1000.00", 31);
        tables.insertDeposit(2, "student", "1000.00", 31);
        tables.insertDeposit(3, "premium", "1000.00", 45);

        assertThat(mvc.post().uri("/time-deposits/balance-updates"))
                .hasStatus(HttpStatus.NO_CONTENT)
                .body().isEmpty();

        assertThat(tables.balancesOrderedById()).containsExactly(
                new BigDecimal("1000.83"),
                new BigDecimal("1002.50"),
                new BigDecimal("1000.00"));
    }
}
