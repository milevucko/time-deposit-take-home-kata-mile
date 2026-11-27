package org.ikigaidigital;

import org.ikigaidigital.domain.BasicInterestStrategy;
import org.ikigaidigital.domain.InterestStrategy;
import org.ikigaidigital.domain.PremiumInterestStrategy;
import org.ikigaidigital.domain.StudentInterestStrategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Adds one month of interest to each deposit, using the {@link InterestStrategy} of its plan type.
 */
public class TimeDepositCalculator {

    private final Map<String, InterestStrategy> strategiesByPlanType = Stream.of(
                    new BasicInterestStrategy(),
                    new StudentInterestStrategy(),
                    new PremiumInterestStrategy())
            .collect(Collectors.toUnmodifiableMap(InterestStrategy::planType, Function.identity()));

    public void updateBalance(List<TimeDeposit> deposits) {
        for (TimeDeposit deposit : deposits) {
            double interest = roundToCents(monthlyInterest(deposit));
            deposit.setBalance(deposit.getBalance() + interest);
        }
    }

    /**
     * Unknown plan types earn no interest. A null plan type counts as unknown. Assumption: the original returned 0
     * for it within 30 days but threw a NullPointerException after that; 0 is kept for both cases. The null check is
     * needed because an unmodifiable map throws on {@code get(null)}.
     */
    private double monthlyInterest(TimeDeposit deposit) {
        String planType = deposit.getPlanType();
        InterestStrategy strategy = planType == null ? null : strategiesByPlanType.get(planType);
        return strategy == null ? 0 : strategy.monthlyInterest(deposit);
    }

    /**
     * Rounds HALF_UP to two decimals. {@code new BigDecimal(double)} is kept on purpose: it rounds the
     * exact binary value, so e.g. 0.015 (really 0.01499...) becomes 0.01. {@code BigDecimal.valueOf}
     * would give 0.02 and change existing results.
     */
    private static double roundToCents(double amount) {
        return new BigDecimal(amount).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
