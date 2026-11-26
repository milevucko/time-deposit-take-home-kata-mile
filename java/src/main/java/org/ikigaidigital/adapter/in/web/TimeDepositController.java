package org.ikigaidigital.adapter.in.web;

import org.ikigaidigital.TimeDeposit;
import org.ikigaidigital.adapter.in.web.api.TimeDepositDto;
import org.ikigaidigital.adapter.in.web.api.TimeDepositsApi;
import org.ikigaidigital.adapter.in.web.api.WithdrawalDto;
import org.ikigaidigital.application.GetTimeDepositsUseCase;
import org.ikigaidigital.application.UpdateBalancesUseCase;
import org.ikigaidigital.domain.TimeDepositWithWithdrawals;
import org.ikigaidigital.domain.Withdrawal;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Implements the interface generated from the OpenAPI contract; routes and status codes come from there. */
@RestController
class TimeDepositController implements TimeDepositsApi {

    private final GetTimeDepositsUseCase getTimeDeposits;
    private final UpdateBalancesUseCase updateBalances;

    TimeDepositController(GetTimeDepositsUseCase getTimeDeposits, UpdateBalancesUseCase updateBalances) {
        this.getTimeDeposits = getTimeDeposits;
        this.updateBalances = updateBalances;
    }

    @Override
    public List<TimeDepositDto> getAllTimeDeposits() {
        return getTimeDeposits.getAll().stream().map(TimeDepositController::toDto).toList();
    }

    @Override
    public void updateAllBalances() {
        updateBalances.updateAllBalances();
    }

    private static TimeDepositDto toDto(TimeDepositWithWithdrawals depositWithWithdrawals) {
        TimeDeposit deposit = depositWithWithdrawals.timeDeposit();
        List<WithdrawalDto> withdrawals = depositWithWithdrawals.withdrawals().stream()
                .map(TimeDepositController::toDto)
                .toList();
        return new TimeDepositDto(deposit.getId(), deposit.getPlanType(), deposit.getBalance(), deposit.getDays(), withdrawals);
    }

    private static WithdrawalDto toDto(Withdrawal withdrawal) {
        return new WithdrawalDto(withdrawal.id(), withdrawal.amount(), withdrawal.date());
    }
}
