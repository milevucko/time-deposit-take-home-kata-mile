package org.ikigaidigital.domain;

/** Student plan: 3% a year, paid monthly, after the first 30 days and only during the first year. */
public class StudentInterestStrategy extends FlatRateInterestStrategy {

    private static final int LAST_INTEREST_DAY = 365;

    @Override
    public String planType() {
        return "student";
    }

    @Override
    protected double annualRate() {
        return 0.03;
    }

    @Override
    protected boolean earnsInterest(int days) {
        return days > INTEREST_FREE_DAYS && days <= LAST_INTEREST_DAY;
    }
}
