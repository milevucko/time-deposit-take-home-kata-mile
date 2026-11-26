package org.ikigaidigital.application;

import org.ikigaidigital.TimeDepositCalculator;

/**
 * Adds one month of interest to every stored deposit.
 * Assumption: only the balance changes; {@code days} is not advanced and withdrawals do not affect
 * the interest, because neither is stated in the requirements.
 */
public class UpdateBalancesUseCase {

    private final TimeDepositRepository timeDeposits;
    private final TimeDepositCalculator calculator;

    public UpdateBalancesUseCase(TimeDepositRepository timeDeposits, TimeDepositCalculator calculator) {
        this.timeDeposits = timeDeposits;
        this.calculator = calculator;
    }

    public void updateAllBalances() {
        timeDeposits.updateAll(calculator::updateBalance);
    }
}
