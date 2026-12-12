package org.ikigaidigital.application.service;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class UpdateBalancesServiceTest {

    private static final LocalDate OPENED = LocalDate.of(2024, 1, 1);

    @Test
    void appliesOneInterestRunToEveryStoredDepositAsOfTheGivenDate() {
        LocalDate asOfDate = LocalDate.of(2024, 2, 16);
        TimeDeposit basic = new TimeDeposit(1, "basic", 10000.00, OPENED);
        TimeDeposit premium = new TimeDeposit(2, "premium", 10000.00, OPENED);
        TimeDeposit unknown = new TimeDeposit(3, "gold", 10000.00, OPENED);
        var service = new UpdateBalancesService(
                new InMemoryTimeDepositRepository(basic, premium, unknown), new TimeDepositCalculator());

        service.updateBalances(asOfDate);

        assertThat(basic.getBalance()).isEqualTo(10008.33);
        assertThat(premium.getBalance()).isEqualTo(10041.67);
        assertThat(unknown.getBalance()).isEqualTo(10000.00);
        assertThat(basic.getLastInterestAppliedDate()).isEqualTo(asOfDate);
        assertThat(unknown.getLastInterestAppliedDate()).isNull();
    }
}
