package org.ikigaidigital.application;

import org.ikigaidigital.TimeDepositCalculator;
import org.ikigaidigital.application.port.out.TimeDepositRepository;

/**
 * Adds one month of interest to every stored deposit.
 * Assumption: only the balance changes; {@code days} is not advanced and withdrawals do not affect
 * the interest, because neither is stated in the requirements.
 */
public class UpdateBalancesUseCase {

    private final TimeDepositRepository timeDepositRepository;
    private final TimeDepositCalculator calculator;

    public UpdateBalancesUseCase(TimeDepositRepository timeDepositRepository, TimeDepositCalculator calculator) {
        this.timeDepositRepository = timeDepositRepository;
        this.calculator = calculator;
    }

    public void updateAllBalances() {
        timeDepositRepository.updateAllBalances(calculator::updateBalance);
    }
}
