package org.ikigaidigital.adapter.out.persistence;

import org.ikigaidigital.TimeDeposit;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDepositWithWithdrawals;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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
    public void updateAllBalances(Consumer<List<TimeDeposit>> balanceUpdate) {
        List<TimeDepositEntity> entities = jpaRepository.findAll();
        List<TimeDeposit> deposits = entities.stream().map(TimeDepositEntityMapper::toDomain).toList();

        balanceUpdate.accept(deposits);

        // deposits.get(i) was created from entities.get(i)
        for (int i = 0; i < entities.size(); i++) {
            entities.get(i).setBalance(TimeDepositEntityMapper.toStoredAmount(deposits.get(i).getBalance()));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimeDepositWithWithdrawals> findAllWithWithdrawals() {
        return jpaRepository.findAllWithWithdrawals().stream()
                .map(TimeDepositEntityMapper::toDomainWithWithdrawals)
                .toList();
    }
}
