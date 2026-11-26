package org.ikigaidigital.domain;

import org.ikigaidigital.TimeDeposit;

/** Student plan: 3% a year, paid monthly, after the first 30 days and only during the first year. */
public class StudentInterestStrategy implements InterestStrategy {

    private static final double ANNUAL_RATE = 0.03;
    private static final int LAST_INTEREST_DAY = 365;

    @Override
    public String planType() {
        return "student";
    }

    @Override
    public double monthlyInterest(TimeDeposit deposit) {
        int days = deposit.getDays();
        if (days <= INTEREST_FREE_DAYS || days > LAST_INTEREST_DAY) {
            return 0;
        }
        return deposit.getBalance() * ANNUAL_RATE / 12;
    }
}
