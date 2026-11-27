package org.ikigaidigital.domain;

import org.ikigaidigital.TimeDeposit;

/**
 * A plan that pays a fixed annual rate, monthly, while the deposit is eligible.
 * Plans differ only in their rate and eligibility rule; a plan whose interest is not
 * "balance * rate / 12" implements {@link InterestStrategy} directly instead.
 */
public abstract class FlatRateInterestStrategy implements InterestStrategy {

    private static final int MONTHS_PER_YEAR = 12;

    protected abstract double annualRate();

    protected abstract boolean earnsInterest(int days);

    @Override
    public final double monthlyInterest(TimeDeposit deposit) {
        if (!earnsInterest(deposit.getDays())) {
            return 0;
        }
        // Keep the original evaluation order (balance * rate / 12) so double results stay identical.
        return deposit.getBalance() * annualRate() / MONTHS_PER_YEAR;
    }
}
