package org.ikigaidigital.adapter.out.persistence;

import org.ikigaidigital.TimeDeposit;
import org.ikigaidigital.application.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDepositWithWithdrawals;
import org.ikigaidigital.domain.Withdrawal;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.function.Consumer;

@Repository
class TimeDepositPersistenceAdapter implements TimeDepositRepository {

    private final TimeDepositJpaRepository jpaRepository;

    TimeDepositPersistenceAdapter(TimeDepositJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    /**
     * The entities stay managed for the whole transaction, so changed balances are flushed on commit as
     * batched UPDATEs (see hibernate.jdbc.batch_size) without loading anything twice.
     */
    @Override
    @Transactional
    public void updateAll(Consumer<List<TimeDeposit>> balanceUpdate) {
        List<TimeDepositEntity> entities = jpaRepository.findAll();
        List<TimeDeposit> deposits = entities.stream().map(TimeDepositPersistenceAdapter::toDomain).toList();

        balanceUpdate.accept(deposits);

        // deposits.get(i) was created from entities.get(i)
        for (int i = 0; i < entities.size(); i++) {
            entities.get(i).setBalance(toStoredAmount(deposits.get(i).getBalance()));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimeDepositWithWithdrawals> findAllWithWithdrawals() {
        return jpaRepository.findAllWithWithdrawals().stream()
                .map(entity -> new TimeDepositWithWithdrawals(
                        toDomain(entity),
                        entity.getWithdrawals().stream().map(TimeDepositPersistenceAdapter::toDomain).toList()))
                .toList();
    }

    private static TimeDeposit toDomain(TimeDepositEntity entity) {
        return new TimeDeposit(entity.getId(), entity.getPlanType(), entity.getBalance().doubleValue(), entity.getDays());
    }

    private static Withdrawal toDomain(WithdrawalEntity entity) {
        return new Withdrawal(entity.getId(), entity.getAmount(), entity.getDate());
    }

    /**
     * The calculator works with doubles and only adds interest rounded to cents, so this rounding only
     * drops floating-point noise such as 1235.6000000000001 to fit the 2-decimal column.
     */
    private static BigDecimal toStoredAmount(double balance) {
        return BigDecimal.valueOf(balance).setScale(2, RoundingMode.HALF_UP);
    }
}
