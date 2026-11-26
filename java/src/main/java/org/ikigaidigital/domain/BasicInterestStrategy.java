package org.ikigaidigital.domain;

import org.ikigaidigital.TimeDeposit;

/** Basic plan: 1% a year, paid monthly, after the first 30 days. */
public class BasicInterestStrategy implements InterestStrategy {

    private static final double ANNUAL_RATE = 0.01;

    @Override
    public String planType() {
        return "basic";
    }

    @Override
    public double monthlyInterest(TimeDeposit deposit) {
        if (deposit.getDays() <= INTEREST_FREE_DAYS) {
            return 0;
        }
        return deposit.getBalance() * ANNUAL_RATE / 12;
    }
}
