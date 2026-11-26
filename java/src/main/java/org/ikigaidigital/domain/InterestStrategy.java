package org.ikigaidigital.domain;

import org.ikigaidigital.TimeDeposit;

/**
 * The interest rule of one plan type. Adding a plan means adding an implementation,
 * not editing a conditional.
 */
public interface InterestStrategy {

    /** No interest is applied during the first 30 days for any of the existing plans. */
    int INTEREST_FREE_DAYS = 30;

    String planType();

    /** One month of interest for the deposit, unrounded; rounding is applied by the caller. */
    double monthlyInterest(TimeDeposit deposit);
}
