package org.ikigaidigital.application;

import org.ikigaidigital.TimeDeposit;
import org.ikigaidigital.TimeDepositCalculator;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDepositWithWithdrawals;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

class UpdateBalancesUseCaseTest {

    @Test
    void appliesOneMonthOfInterestToEveryStoredDeposit() {
        InMemoryTimeDepositRepository repository = new InMemoryTimeDepositRepository(List.of(
                new TimeDeposit(1, "basic", 1200.00, 31),
                new TimeDeposit(2, "premium", 1200.00, 46)));

        new UpdateBalancesUseCase(repository, new TimeDepositCalculator()).updateAllBalances();

        assertThat(repository.deposits)
                .extracting(TimeDeposit::getBalance)
                .containsExactly(1201.00, 1205.00);
    }

    /** A hand-written fake instead of a mock, so the test checks outcomes rather than calls. */
    private static final class InMemoryTimeDepositRepository implements TimeDepositRepository {

        private final List<TimeDeposit> deposits;

        private InMemoryTimeDepositRepository(List<TimeDeposit> deposits) {
            this.deposits = deposits;
        }

        @Override
        public void updateAllBalances(Consumer<List<TimeDeposit>> balanceUpdate) {
            balanceUpdate.accept(deposits);
        }

        @Override
        public List<TimeDepositWithWithdrawals> findAllWithWithdrawals() {
            throw new UnsupportedOperationException("not used by this use case");
        }
    }
}
