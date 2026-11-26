package org.ikigaidigital.domain;

import org.ikigaidigital.TimeDeposit;

import java.util.List;

/**
 * A deposit together with its withdrawals. The shared {@link TimeDeposit} class is left untouched,
 * so withdrawals are attached here instead of being added to it.
 */
public record TimeDepositWithWithdrawals(TimeDeposit timeDeposit, List<Withdrawal> withdrawals) {
}
