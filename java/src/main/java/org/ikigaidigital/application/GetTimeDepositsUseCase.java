package org.ikigaidigital.application;

import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDepositWithWithdrawals;

import java.util.List;

public class GetTimeDepositsUseCase {

    private final TimeDepositRepository timeDepositRepository;

    public GetTimeDepositsUseCase(TimeDepositRepository timeDepositRepository) {
        this.timeDepositRepository = timeDepositRepository;
    }

    public List<TimeDepositWithWithdrawals> getAll() {
        return timeDepositRepository.findAllWithWithdrawals();
    }
}
