package org.ikigaidigital.domain;

import org.ikigaidigital.TimeDeposit;

/**
 * Premium plan: 5% a year, paid monthly, starting after 45 days.
 * The 45-day start already covers the general 30 interest-free days.
 */
public class PremiumInterestStrategy implements InterestStrategy {

    private static final double ANNUAL_RATE = 0.05;
    private static final int INTEREST_FREE_DAYS_PREMIUM = 45;

    @Override
    public String planType() {
        return "premium";
    }

    @Override
    public double monthlyInterest(TimeDeposit deposit) {
        if (deposit.getDays() <= INTEREST_FREE_DAYS_PREMIUM) {
            return 0;
        }
        return deposit.getBalance() * ANNUAL_RATE / 12;
    }
}
