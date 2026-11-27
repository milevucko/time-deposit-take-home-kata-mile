package org.ikigaidigital.adapter.in.web;

import org.ikigaidigital.TimeDeposit;
import org.ikigaidigital.adapter.in.web.api.TimeDepositDto;
import org.ikigaidigital.adapter.in.web.api.WithdrawalDto;
import org.ikigaidigital.domain.TimeDepositWithWithdrawals;
import org.ikigaidigital.domain.Withdrawal;

import java.util.List;

/** Maps domain objects to the DTOs generated from the OpenAPI contract. */
final class TimeDepositDtoMapper {

    private TimeDepositDtoMapper() {
    }

    static TimeDepositDto toDto(TimeDepositWithWithdrawals depositWithWithdrawals) {
        TimeDeposit deposit = depositWithWithdrawals.timeDeposit();
        List<WithdrawalDto> withdrawals = depositWithWithdrawals.withdrawals().stream()
                .map(TimeDepositDtoMapper::toDto)
                .toList();
        return new TimeDepositDto(deposit.getId(), deposit.getPlanType(), deposit.getBalance(), deposit.getDays(), withdrawals);
    }

    private static WithdrawalDto toDto(Withdrawal withdrawal) {
        return new WithdrawalDto(withdrawal.id(), withdrawal.amount(), withdrawal.date());
    }
}
