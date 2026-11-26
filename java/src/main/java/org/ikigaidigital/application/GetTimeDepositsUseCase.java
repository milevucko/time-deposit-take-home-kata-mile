package org.ikigaidigital.application;

import org.ikigaidigital.domain.TimeDepositWithWithdrawals;

import java.util.List;

public class GetTimeDepositsUseCase {

    private final TimeDepositRepository timeDeposits;

    public GetTimeDepositsUseCase(TimeDepositRepository timeDeposits) {
        this.timeDeposits = timeDeposits;
    }

    public List<TimeDepositWithWithdrawals> getAll() {
        return timeDeposits.findAllWithWithdrawals();
    }
}
