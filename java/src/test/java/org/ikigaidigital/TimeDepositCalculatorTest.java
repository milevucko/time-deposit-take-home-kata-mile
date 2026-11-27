package org.ikigaidigital;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Characterization tests: they pin the exact current output of {@link TimeDepositCalculator#updateBalance},
 * which is correct by definition, so the refactoring can be verified against it.
 */
class TimeDepositCalculatorTest {

    private final TimeDepositCalculator calculator = new TimeDepositCalculator();

    // A balance of 1200 makes one month of interest a round number: basic 1.00, student 3.00, premium 5.00.
    @ParameterizedTest(name = "{0} plan at {1} days: 1200.00 -> {2}")
    @CsvSource({
            // No interest during the first 30 days, for every plan
            "basic,    29, 1200.00",
            "basic,    30, 1200.00",
            "basic,    31, 1201.00",
            "student,  29, 1200.00",
            "student,  30, 1200.00",
            "student,  31, 1203.00",
            "premium,  29, 1200.00",
            "premium,  30, 1200.00",
            "premium,  31, 1200.00",
            // Premium interest starts after 45 days
            "premium,  45, 1200.00",
            "premium,  46, 1205.00",
            // Student interest stops after one year
            "student, 365, 1203.00",
            "student, 366, 1200.00",
            // Unknown plan types get no interest; matching is case-sensitive
            "gold,     31, 1200.00",
            "Basic,    31, 1200.00",
            // A missing plan type (empty value = null) is treated as unknown. At 30 days this pins the original
            // result; after 30 days the original threw a NullPointerException, so 0 interest is an assumption.
            ",         30, 1200.00",
            ",         31, 1200.00",
    })
    void appliesOneMonthOfInterestAccordingToPlanAndDays(String planType, int days, double expectedBalance) {
        TimeDeposit deposit = new TimeDeposit(1, planType, 1200.00, days);

        calculator.updateBalance(List.of(deposit));

        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
    }

    @Test
    void roundsInterestHalfUpToTwoDecimals() {
        // 6.00 * 1% / 12 = 0.005 -> rounds up to 0.01
        TimeDeposit deposit = new TimeDeposit(1, "basic", 6.00, 31);

        calculator.updateBalance(List.of(deposit));

        assertThat(deposit.getBalance()).isEqualTo(6.01);
    }

    @Test
    void roundsTheExactBinaryValueOfTheInterestNotItsDecimalRepresentation() {
        // 18.00 * 1% / 12 is the double 0.01499999..., so new BigDecimal(double) rounds it down to 0.01.
        // BigDecimal.valueOf(double) would round "0.015" up to 0.02 -- the refactoring must not change this.
        TimeDeposit deposit = new TimeDeposit(1, "basic", 18.00, 31);

        calculator.updateBalance(List.of(deposit));

        assertThat(deposit.getBalance()).isEqualTo(18.01);
    }

    @Test
    void roundsOnlyTheInterestNotTheResultingBalance() {
        // Interest 1000.123 * 1% / 12 = 0.8334... rounds to 0.83; the balance keeps its third decimal.
        TimeDeposit deposit = new TimeDeposit(1, "basic", 1000.123, 31);

        calculator.updateBalance(List.of(deposit));

        assertThat(deposit.getBalance()).isEqualTo(1000.123 + 0.83);
    }

    @Test
    void updatesEveryDepositInTheList() {
        TimeDeposit basic = new TimeDeposit(1, "basic", 1200.00, 31);
        TimeDeposit student = new TimeDeposit(2, "student", 1200.00, 31);
        TimeDeposit premium = new TimeDeposit(3, "premium", 1200.00, 46);

        calculator.updateBalance(List.of(basic, student, premium));

        assertThat(List.of(basic.getBalance(), student.getBalance(), premium.getBalance()))
                .containsExactly(1201.00, 1203.00, 1205.00);
    }
}
