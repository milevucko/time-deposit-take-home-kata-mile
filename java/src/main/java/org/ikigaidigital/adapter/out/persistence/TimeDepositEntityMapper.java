package org.ikigaidigital.adapter.out.persistence;

import org.ikigaidigital.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositWithWithdrawals;
import org.ikigaidigital.domain.Withdrawal;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Maps JPA entities to domain objects, so entities never leave the persistence adapter. */
final class TimeDepositEntityMapper {

    private TimeDepositEntityMapper() {
    }

    static TimeDeposit toDomain(TimeDepositEntity entity) {
        return new TimeDeposit(entity.getId(), entity.getPlanType(), entity.getBalance().doubleValue(), entity.getDays());
    }

    static TimeDepositWithWithdrawals toDomainWithWithdrawals(TimeDepositEntity entity) {
        return new TimeDepositWithWithdrawals(
                toDomain(entity),
                entity.getWithdrawals().stream().map(TimeDepositEntityMapper::toDomain).toList());
    }

    /**
     * The calculator works with doubles and only adds interest rounded to cents, so this rounding only
     * drops floating-point noise such as 1235.6000000000001 to fit the 2-decimal column.
     */
    static BigDecimal toStoredAmount(double balance) {
        return BigDecimal.valueOf(balance).setScale(2, RoundingMode.HALF_UP);
    }

    private static Withdrawal toDomain(WithdrawalEntity entity) {
        return new Withdrawal(entity.getId(), entity.getAmount(), entity.getDate());
    }
}
