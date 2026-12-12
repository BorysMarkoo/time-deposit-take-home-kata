package org.ikigaidigital.adapter.in.web;

import io.swagger.v3.oas.annotations.media.Schema;
import org.ikigaidigital.domain.TimeDeposit;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Schema(name = "TimeDeposit")
record TimeDepositResponse(
        @Schema(example = "1") int id,
        @Schema(example = "basic") String planType,
        @Schema(example = "10008.33") BigDecimal balance,
        @Schema(example = "2024-01-01") LocalDate openedDate,
        @Schema(example = "2024-02-16", nullable = true) LocalDate lastInterestAppliedDate,
        List<WithdrawalResponse> withdrawals) {

    static TimeDepositResponse from(TimeDeposit deposit) {
        return new TimeDepositResponse(
                deposit.getId(),
                deposit.getPlanType(),
                BigDecimal.valueOf(deposit.getBalance()).setScale(2, RoundingMode.HALF_UP),
                deposit.getOpenedDate(),
                deposit.getLastInterestAppliedDate(),
                deposit.getWithdrawals().stream().map(WithdrawalResponse::from).toList());
    }
}
