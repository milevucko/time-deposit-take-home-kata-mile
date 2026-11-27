package org.ikigaidigital.domain;

/**
 * Premium plan: 5% a year, paid monthly, starting after 45 days.
 * The 45-day start already covers the general 30 interest-free days.
 */
public class PremiumInterestStrategy extends FlatRateInterestStrategy {

    private static final int INTEREST_FREE_DAYS_PREMIUM = 45;

    @Override
    public String planType() {
        return "premium";
    }

    @Override
    protected double annualRate() {
        return 0.05;
    }

    @Override
    protected boolean earnsInterest(int days) {
        return days > INTEREST_FREE_DAYS_PREMIUM;
    }
}
