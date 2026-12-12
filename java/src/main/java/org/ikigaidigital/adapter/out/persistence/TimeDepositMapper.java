package org.ikigaidigital.adapter.out.persistence;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Converts between JPA entities and the domain model. */
final class TimeDepositMapper {

    private TimeDepositMapper() {
    }

    static TimeDeposit toDomain(TimeDepositEntity entity, List<WithdrawalEntity> withdrawals) {
        return new TimeDeposit(
                entity.getId(),
                entity.getPlanType(),
                entity.getBalance().doubleValue(),
                entity.getOpenedDate(),
                entity.getLastInterestAppliedDate(),
                withdrawals.stream().map(TimeDepositMapper::toDomain).toList());
    }

    /** Copies the fields an interest run can change; the balance is stored in cents, half-up. */
    static void copyInterestFields(TimeDeposit deposit, TimeDepositEntity entity) {
        entity.setBalance(BigDecimal.valueOf(deposit.getBalance()).setScale(2, RoundingMode.HALF_UP));
        entity.setLastInterestAppliedDate(deposit.getLastInterestAppliedDate());
    }

    private static Withdrawal toDomain(WithdrawalEntity entity) {
        return new Withdrawal(entity.getId(), entity.getAmount(), entity.getDate());
    }
}
