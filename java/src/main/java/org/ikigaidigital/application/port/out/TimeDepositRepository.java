package org.ikigaidigital.application.port.out;

import org.ikigaidigital.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositWithWithdrawals;

import java.util.List;
import java.util.function.Consumer;

/** Outbound port for storing time deposits. */
public interface TimeDepositRepository {

    /**
     * Loads all deposits, lets {@code balanceUpdate} change their balances and stores the new balances,
     * all in one transaction. The transaction lives in the adapter so the application layer stays
     * free of Spring; the adapter is also the place to add chunking if the table grows too large.
     */
    void updateAllBalances(Consumer<List<TimeDeposit>> balanceUpdate);

    List<TimeDepositWithWithdrawals> findAllWithWithdrawals();
}
