package org.ikigaidigital.domain;

/** Basic plan: 1% a year, paid monthly, after the first 30 days. */
public class BasicInterestStrategy extends FlatRateInterestStrategy {

    @Override
    public String planType() {
        return "basic";
    }

    @Override
    protected double annualRate() {
        return 0.01;
    }

    @Override
    protected boolean earnsInterest(int days) {
        return days > INTEREST_FREE_DAYS;
    }
}
